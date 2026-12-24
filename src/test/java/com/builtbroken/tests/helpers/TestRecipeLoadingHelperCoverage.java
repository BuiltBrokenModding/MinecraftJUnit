package com.builtbroken.tests.helpers;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Bootstrap;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ItemExistsCondition;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
public class TestRecipeLoadingHelperCoverage
{
    private static boolean itemExistsConditionRegistered;
    private TestManager manager;
    private FakeWorldServer world;
    private Path testRoot;

    @BeforeEach
    public void setUp() throws IOException
    {
        Bootstrap.register();
        if (!itemExistsConditionRegistered)
        {
            CraftingHelper.register(ItemExistsCondition.Serializer.INSTANCE);
            itemExistsConditionRegistered = true;
        }
        manager = new TestManager("recipe-loader-coverage", Assertions::fail);
        world = manager.getWorld();
        Path temporaryDirectory = Paths.get("build", "tmp");
        Files.createDirectories(temporaryDirectory);
        testRoot = Files.createTempDirectory(temporaryDirectory, "recipe-loader-");
    }

    @AfterEach
    public void tearDown() throws IOException
    {
        if (manager != null)
        {
            manager.tearDownTest();
        }
        if (testRoot != null && Files.exists(testRoot))
        {
            try (java.util.stream.Stream<Path> paths = Files.walk(testRoot))
            {
                paths.sorted(Comparator.reverseOrder()).forEach(path ->
                {
                    try
                    {
                        Files.deleteIfExists(path);
                    }
                    catch (IOException e)
                    {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
    }

    @Test
    public void testRecipeFileAndFolderValidationAndEmptyFolder() throws IOException
    {
        Path emptyFolder = testRoot.resolve("empty");
        Files.createDirectories(emptyFolder);
        Assertions.assertEquals(0, RecipeLoadingHelper.loadRecipes(world, "coverage", emptyFolder));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> RecipeLoadingHelper.loadRecipes(world, "coverage", testRoot.resolve("missing")));

        Assertions.assertThrows(NullPointerException.class,
                () -> RecipeLoadingHelper.loadRecipes(null, "coverage", emptyFolder));
        Assertions.assertThrows(NullPointerException.class,
                () -> RecipeLoadingHelper.loadRecipes(world, null, emptyFolder));
        Assertions.assertThrows(NullPointerException.class,
                () -> RecipeLoadingHelper.loadRecipes(world, "coverage", null));
        Assertions.assertThrows(NullPointerException.class,
                () -> RecipeLoadingHelper.loadRecipe(null, new ResourceLocation("coverage", "one"), testRoot.resolve("one.json")));
        Assertions.assertThrows(NullPointerException.class,
                () -> RecipeLoadingHelper.loadRecipe(world, null, testRoot.resolve("one.json")));
        Assertions.assertThrows(NullPointerException.class,
                () -> RecipeLoadingHelper.loadRecipe(world, new ResourceLocation("coverage", "one"), null));
    }

    @Test
    public void testFolderLoadsNestedRecipesAndSkipsNonRecipesAndUnderscoreFiles() throws IOException
    {
        Path recipes = testRoot.resolve("folder-recipes");
        writeRecipe(recipes.resolve("nested/oak_planks.json"), shapelessOakPlanksRecipe());
        writeRecipe(recipes.resolve("_private.json"), shapelessOakPlanksRecipe());
        writeRecipe(recipes.resolve("notes.txt"), "not a recipe");

        Assertions.assertEquals(1, RecipeLoadingHelper.loadRecipes(world, "coverage", recipes));
        Assertions.assertTrue(world.getRecipeManager().getRecipe(new ResourceLocation("coverage", "nested/oak_planks")).isPresent());
        Assertions.assertFalse(world.getRecipeManager().getRecipe(new ResourceLocation("coverage", "_private")).isPresent());
    }

    @Test
    public void testSelectedRecipeMayBeRejectedByForgeConditions() throws IOException
    {
        Path recipe = testRoot.resolve("disabled.json");
        writeRecipe(recipe, "{\"conditions\":[{\"type\":\"forge:item_exists\",\"item\":\"coverage:missing_item\"}]," +
                "\"type\":\"minecraft:crafting_shapeless\",\"ingredients\":[{\"item\":\"minecraft:oak_log\"}]," +
                "\"result\":{\"item\":\"minecraft:oak_planks\",\"count\":4}}");

        Assertions.assertFalse(RecipeLoadingHelper.loadRecipe(world, new ResourceLocation("coverage", "disabled"), recipe));
        Assertions.assertFalse(world.getRecipeManager().getRecipe(new ResourceLocation("coverage", "disabled")).isPresent());
    }

    @Test
    public void testMalformedRecipesAndMissingClasspathResourcesFailClearly() throws IOException
    {
        Path malformed = testRoot.resolve("malformed.json");
        writeRecipe(malformed, "{");
        Assertions.assertThrows(IOException.class,
                () -> RecipeLoadingHelper.loadRecipe(world, new ResourceLocation("coverage", "malformed"), malformed));

        Assertions.assertThrows(IOException.class,
                () -> RecipeLoadingHelper.loadRecipes(world, TestRecipeLoadingHelperCoverage.class, "missing_coverage_namespace"));
        Assertions.assertTrue(RecipeLoadingHelper.loadRecipes(world, String.class, "minecraftjunit") > 0);

        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(null);
        try
        {
            Assertions.assertThrows(IllegalStateException.class,
                    () -> RecipeLoadingHelper.loadRecipes(world, String.class, "missing_coverage_namespace"));
        }
        finally
        {
            Thread.currentThread().setContextClassLoader(previous);
        }
    }

    @Test
    public void testDirectoryClasspathAndNestedItemTagsLoadFromModClassLoader() throws Exception
    {
        Path classpath = testRoot.resolve("classpath");
        String namespace = "coverage_directory";
        Path recipes = classpath.resolve("data/" + namespace + "/recipes");
        writeRecipe(recipes.resolve("tagged.json"), "{\"type\":\"minecraft:crafting_shapeless\"," +
                "\"ingredients\":[{\"tag\":\"coverage_directory:outer\"}]," +
                "\"result\":{\"item\":\"minecraft:oak_planks\",\"count\":4}," +
                "\"metadata\":{\"tag\":17,\"nested\":{\"tag\":{}}}}");
        writeRecipe(classpath.resolve("data/" + namespace + "/tags/items/outer.json"),
                "{\"values\":[\"#coverage_directory:inner\",\"minecraft:oak_log\"]}");
        writeRecipe(classpath.resolve("data/" + namespace + "/tags/items/inner.json"),
                "{\"values\":[\"minecraft:oak_log\"]}");
        writeRecipe(classpath.resolve("data/" + namespace + "/tags/items/missing.json"), "{\"values\":[]}");
        Path additionalClasspath = testRoot.resolve("additional-classpath");
        writeRecipe(additionalClasspath.resolve("data/" + namespace + "/tags/items/outer.json"),
                "{\"values\":[\"#coverage_directory:inner\",\"minecraft:oak_log\"]}");

        try (URLClassLoader loader = new URLClassLoader(new URL[]{classpath.toUri().toURL(), additionalClasspath.toUri().toURL()}, getClass().getClassLoader()))
        {
            Class<?> resourceClass = java.lang.reflect.Proxy.getProxyClass(loader, Runnable.class);
            Assertions.assertEquals(1, RecipeLoadingHelper.loadRecipes(world, resourceClass, namespace));
            Assertions.assertTrue(world.getRecipeManager().getRecipe(new ResourceLocation(namespace, "tagged")).isPresent());

            ResourceLocation alreadyVisited = new ResourceLocation(namespace, "already_visited");
            Set<ResourceLocation> visited = new HashSet<>();
            visited.add(alreadyVisited);
            Map<ResourceLocation, Tag.Builder<Item>> builders = new LinkedHashMap<>();
            java.lang.reflect.Method loadItemTag = RecipeLoadingHelper.class.getDeclaredMethod("loadItemTag",
                    ResourceLocation.class, ClassLoader.class, Map.class, Set.class);
            loadItemTag.setAccessible(true);
            loadItemTag.invoke(null, alreadyVisited, loader, builders, visited);
            Assertions.assertTrue(builders.isEmpty());
        }
    }

    @Test
    public void testJarClasspathRecipesAndResourceFiltering() throws Exception
    {
        Path jar = testRoot.resolve("recipes.jar");
        String namespace = "coverage_jar";
        try (OutputStream fileOutput = Files.newOutputStream(jar);
             JarOutputStream jarOutput = new JarOutputStream(fileOutput))
        {
            addJarEntry(jarOutput, "data/" + namespace + "/recipes/");
            addJarEntry(jarOutput, "data/" + namespace + "/recipes/nested/oak_planks.json",
                    "{\"type\":\"minecraft:crafting_shapeless\",\"ingredients\":[{\"tag\":\"coverage_jar:jar_tag\"}]," +
                            "\"result\":{\"item\":\"minecraft:oak_planks\",\"count\":4}}");
            addJarEntry(jarOutput, "data/" + namespace + "/recipes/_ignored.json", shapelessOakPlanksRecipe());
            addJarEntry(jarOutput, "data/" + namespace + "/recipes/readme.txt", "not json");
            addJarEntry(jarOutput, "data/" + namespace + "/tags/items/jar_tag.json",
                    "{\"values\":[\"minecraft:oak_log\"]}");
        }

        try (URLClassLoader loader = new URLClassLoader(new URL[]{jar.toUri().toURL()}, getClass().getClassLoader()))
        {
            Class<?> resourceClass = java.lang.reflect.Proxy.getProxyClass(loader, Runnable.class);
            Assertions.assertEquals(1, RecipeLoadingHelper.loadRecipes(world, resourceClass, namespace));
            Assertions.assertTrue(world.getRecipeManager().getRecipe(new ResourceLocation(namespace, "nested/oak_planks")).isPresent());
            Assertions.assertFalse(world.getRecipeManager().getRecipe(new ResourceLocation(namespace, "_ignored")).isPresent());
        }
    }

    @Test
    public void testClasspathDiscoveryFromUrlsAndUnsupportedClassLoaders() throws Exception
    {
        String namespace = "coverage_scan";
        Path firstClasspath = testRoot.resolve("scan-first");
        Path secondClasspath = testRoot.resolve("scan-second");
        String recipePath = "data/" + namespace + "/recipes/shared.json";
        writeRecipe(firstClasspath.resolve(recipePath), shapelessOakPlanksRecipe());
        writeRecipe(secondClasspath.resolve(recipePath), shapelessOakPlanksRecipe());

        try (URLClassLoader loader = new URLClassLoader(
                new URL[]{firstClasspath.toUri().toURL(), secondClasspath.toUri().toURL()}, getClass().getClassLoader())
        {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException
            {
                return Collections.enumeration(Collections.<URL>emptyList());
            }
        })
        {
            Class<?> resourceClass = java.lang.reflect.Proxy.getProxyClass(loader, Runnable.class);
            Assertions.assertEquals(1, RecipeLoadingHelper.loadRecipes(world, resourceClass, namespace));
        }

        invokeAddResourcesFromClasspath(new ClassLoader() { }, namespace, new ArrayList<Object>());

        URL webUrl = new URL("http://example.invalid/resources");
        try (URLClassLoader loader = new URLClassLoader(new URL[]{webUrl}, getClass().getClassLoader()))
        {
            invokeAddResourcesFromClasspath(loader, namespace, new ArrayList<Object>());
        }

        Path regularFile = testRoot.resolve("not-a-jar.txt");
        writeRecipe(regularFile, "ignored");
        try (URLClassLoader loader = new URLClassLoader(new URL[]{regularFile.toUri().toURL()}, getClass().getClassLoader()))
        {
            invokeAddResourcesFromClasspath(loader, namespace, new ArrayList<Object>());
        }

        URL missingFileUrl = testRoot.resolve("missing-classpath-entry.jar").toUri().toURL();
        try (URLClassLoader loader = new URLClassLoader(new URL[]{missingFileUrl}, getClass().getClassLoader()))
        {
            invokeAddResourcesFromClasspath(loader, namespace, new ArrayList<Object>());
        }

        URL malformedFileUrl = new URL("file:/C:/invalid path");
        try (URLClassLoader loader = new URLClassLoader(new URL[]{malformedFileUrl}, getClass().getClassLoader()))
        {
            InvocationTargetException failure = Assertions.assertThrows(InvocationTargetException.class,
                    () -> invokeAddResourcesFromClasspath(loader, namespace, new ArrayList<Object>()));
            Assertions.assertTrue(failure.getCause() instanceof IOException);
        }
    }

    @Test
    public void testRecipeRootProtocolAndJarPrefixFallbacks() throws Exception
    {
        String namespace = "coverage_root";
        String recipeRoot = "data/" + namespace + "/recipes";
        Path jar = testRoot.resolve("root-recipes.jar");
        try (OutputStream fileOutput = Files.newOutputStream(jar);
             JarOutputStream jarOutput = new JarOutputStream(fileOutput))
        {
            addJarEntry(jarOutput, recipeRoot + "/");
            addJarEntry(jarOutput, recipeRoot + "/root.json", shapelessOakPlanksRecipe());
        }

        java.lang.reflect.Method addRoot = RecipeLoadingHelper.class.getDeclaredMethod("addResourcesFromRoot",
                URL.class, String.class, String.class, List.class);
        addRoot.setAccessible(true);
        List<Object> resources = new ArrayList<>();
        URL jarRoot = new URL("jar:" + jar.toUri().toURL().toExternalForm() + "!/");
        addRoot.invoke(null, jarRoot, recipeRoot, namespace, resources);
        URL directoryJarRoot = new URL("jar:" + jar.toUri().toURL().toExternalForm() + "!/" + recipeRoot + "/");
        addRoot.invoke(null, directoryJarRoot, recipeRoot, namespace, resources);
        Assertions.assertEquals(2, resources.size());

        InvocationTargetException unsupported = Assertions.assertThrows(InvocationTargetException.class,
                () -> addRoot.invoke(null, new URL("http://example.invalid/recipes"), recipeRoot, namespace,
                        new ArrayList<Object>()));
        Assertions.assertTrue(unsupported.getCause() instanceof IOException);
        InvocationTargetException invalidUri = Assertions.assertThrows(InvocationTargetException.class,
                () -> addRoot.invoke(null, new URL("file:/C:/invalid path"), recipeRoot, namespace,
                        new ArrayList<Object>()));
        Assertions.assertTrue(invalidUri.getCause() instanceof IOException);
    }

    @Test
    public void testDisabledRecipesAndMalformedItemTags() throws Exception
    {
        Path disabledRecipes = testRoot.resolve("disabled-recipes");
        writeRecipe(disabledRecipes.resolve("disabled.json"), "{\"conditions\":[{\"type\":\"forge:item_exists\"," +
                "\"item\":\"coverage:missing_item\"}],\"type\":\"minecraft:crafting_shapeless\"," +
                "\"ingredients\":[{\"item\":\"minecraft:oak_log\"}],\"result\":{\"item\":\"minecraft:oak_planks\"}}");
        Assertions.assertEquals(0, RecipeLoadingHelper.loadRecipes(world, "coverage_disabled", disabledRecipes));

        Path classpath = testRoot.resolve("broken-tag-classpath");
        String namespace = "coverage_broken_tag";
        writeRecipe(classpath.resolve("data/" + namespace + "/recipes/broken.json"),
                "{\"type\":\"minecraft:crafting_shapeless\",\"ingredients\":[{\"tag\":\"coverage_broken_tag:broken\"}]," +
                        "\"result\":{\"item\":\"minecraft:oak_planks\"}}");
        writeRecipe(classpath.resolve("data/" + namespace + "/tags/items/broken.json"), "{");
        try (URLClassLoader loader = new URLClassLoader(new URL[]{classpath.toUri().toURL()}, getClass().getClassLoader()))
        {
            Class<?> resourceClass = java.lang.reflect.Proxy.getProxyClass(loader, Runnable.class);
            Assertions.assertThrows(IOException.class, () -> RecipeLoadingHelper.loadRecipes(world, resourceClass, namespace));
        }
    }

    @Test
    public void testItemTagCopyAndClassLoaderFallbackPaths() throws Exception
    {
        Method copyItemTags = RecipeLoadingHelper.class.getDeclaredMethod("copyItemTags");
        copyItemTags.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ResourceLocation, Tag.Builder<Item>> previousTags =
                (Map<ResourceLocation, Tag.Builder<Item>>) copyItemTags.invoke(null);
        try
        {
            Map<ResourceLocation, Tag.Builder<Item>> seededTags = new LinkedHashMap<>(previousTags);
            Tag.Builder<Item> builder = Tag.Builder.create();
            builder.add(Items.OAK_LOG);
            seededTags.put(new ResourceLocation("coverage", "existing_tag"), builder);
            ItemTags.getCollection().registerAll(seededTags);

            Method loadItemTags = RecipeLoadingHelper.class.getDeclaredMethod("loadItemTags", Class.class, List.class);
            loadItemTags.setAccessible(true);
            loadItemTags.invoke(null, TestRecipeLoadingHelperCoverage.class, Collections.emptyList());

            Method loadItemTag = RecipeLoadingHelper.class.getDeclaredMethod("loadItemTag",
                    ResourceLocation.class, ClassLoader.class, Map.class, Set.class);
            loadItemTag.setAccessible(true);
            loadItemTag.invoke(null, new ResourceLocation("coverage", "missing_resource"),
                    getClass().getClassLoader(), new LinkedHashMap<ResourceLocation, Tag.Builder<Item>>(), new HashSet<ResourceLocation>());

            ClassLoader previousLoader = Thread.currentThread().getContextClassLoader();
            try
            {
                Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
                loadItemTags.invoke(null, String.class, Collections.emptyList());
                Thread.currentThread().setContextClassLoader(null);
                InvocationTargetException noLoader = Assertions.assertThrows(InvocationTargetException.class,
                        () -> loadItemTags.invoke(null, String.class, Collections.emptyList()));
                Assertions.assertTrue(noLoader.getCause() instanceof IllegalStateException);
            }
            finally
            {
                Thread.currentThread().setContextClassLoader(previousLoader);
            }
        }
        finally
        {
            ItemTags.getCollection().registerAll(previousTags);
        }
    }

    @Test
    public void testItemTagRejectsUnsupportedJsonValueTypes() throws Exception
    {
        String namespace = "coverage_tag_values";
        Path classpath = testRoot.resolve("tag-value-types");
        writeRecipe(classpath.resolve("data/" + namespace + "/tags/items/numeric.json"), "{\"values\":[7]}");
        writeRecipe(classpath.resolve("data/" + namespace + "/tags/items/object.json"), "{\"values\":[{}]}");
        writeRecipe(classpath.resolve("data/" + namespace + "/tags/items/no_values.json"), "{}");

        try (URLClassLoader loader = new URLClassLoader(new URL[]{classpath.toUri().toURL()}, getClass().getClassLoader()))
        {
            Method loadItemTag = RecipeLoadingHelper.class.getDeclaredMethod("loadItemTag",
                    ResourceLocation.class, ClassLoader.class, Map.class, Set.class);
            loadItemTag.setAccessible(true);
            for (String tag : new String[]{"numeric", "object", "no_values"})
            {
                InvocationTargetException failure = Assertions.assertThrows(InvocationTargetException.class,
                        () -> loadItemTag.invoke(null, new ResourceLocation(namespace, tag), loader,
                                new LinkedHashMap<ResourceLocation, Tag.Builder<Item>>(), new HashSet<ResourceLocation>()));
                Assertions.assertNotNull(failure.getCause());
            }
        }
    }

    private static void invokeAddResourcesFromClasspath(ClassLoader classLoader, String namespace, List<Object> resources)
            throws Exception
    {
        Method method = RecipeLoadingHelper.class.getDeclaredMethod("addResourcesFromClasspath",
                ClassLoader.class, String.class, String.class, List.class);
        method.setAccessible(true);
        method.invoke(null, classLoader, "data/" + namespace + "/recipes", namespace, resources);
    }

    private static String shapelessOakPlanksRecipe()
    {
        return "{\"type\":\"minecraft:crafting_shapeless\",\"ingredients\":[{\"item\":\"minecraft:oak_log\"}]," +
                "\"result\":{\"item\":\"minecraft:oak_planks\",\"count\":4}}";
    }

    private static void writeRecipe(Path path, String json) throws IOException
    {
        Files.createDirectories(path.getParent());
        Files.write(path, json.getBytes(StandardCharsets.UTF_8));
    }

    private static void addJarEntry(JarOutputStream jarOutput, String name) throws IOException
    {
        jarOutput.putNextEntry(new JarEntry(name));
        jarOutput.closeEntry();
    }

    private static void addJarEntry(JarOutputStream jarOutput, String name, String content) throws IOException
    {
        jarOutput.putNextEntry(new JarEntry(name));
        jarOutput.write(content.getBytes(StandardCharsets.UTF_8));
        jarOutput.closeEntry();
    }
}