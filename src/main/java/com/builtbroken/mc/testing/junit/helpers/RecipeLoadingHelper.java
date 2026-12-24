package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.RecipeManager;
import net.minecraft.item.Item;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.VanillaIngredientSerializer;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Loads recipe JSON files into a world's recipe manager for tests.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RecipeLoadingHelper
{
    /**
     * Loads vanilla recipes available on the runtime classpath.
     *
     * @return the number of recipes loaded
     */
    public static int loadVanillaRecipes(World world) throws IOException
    {
        return loadRecipes(world, RecipeLoadingHelper.class, "minecraft");
    }

    /**
     * Loads one recipe JSON file using its explicit recipe ID.
     *
     * @return true if the recipe's Forge conditions allowed it to load
     */
    public static boolean loadRecipe(World world, ResourceLocation recipeId, Path recipeFile) throws IOException
    {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(recipeId, "recipeId");
        Objects.requireNonNull(recipeFile, "recipeFile");
        RecipeResource resource = new RecipeResource(recipeId, recipeFile.toUri().toURL());
        synchronized (ItemTags.getCollection())
        {
            Map<ResourceLocation, Tag.Builder<Item>> previousTags = copyItemTags();
            try
            {
                loadItemTags(RecipeLoadingHelper.class, Collections.singletonList(resource));

                IRecipe<?> recipe;
                try (InputStream input = Files.newInputStream(recipeFile))
                {
                    recipe = readRecipe(recipeId, input);
                }

                if (recipe == null)
                {
                    return false;
                }
                world.getRecipeManager().func_223389_a(Collections.singletonList(recipe));
                return true;
            }
            finally
            {
                ItemTags.getCollection().registerAll(previousTags);
            }
        }
    }

    /**
     * Loads all recipe JSON files below a recipes directory. IDs are derived from paths relative to that directory.
     *
     * @return the number of recipes loaded
     */
    public static int loadRecipes(World world, String namespace, Path recipeDirectory) throws IOException
    {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(namespace, "namespace");
        Objects.requireNonNull(recipeDirectory, "recipeDirectory");
        if (!Files.isDirectory(recipeDirectory))
        {
            throw new IllegalArgumentException("Recipe path is not a directory: " + recipeDirectory);
        }

        List<RecipeResource> resources = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(recipeDirectory))
        {
            List<Path> recipeFiles = paths.filter(Files::isRegularFile)
                    .filter(RecipeLoadingHelper::isRecipeFile)
                    .sorted()
                    .collect(Collectors.toList());
            for (Path path : recipeFiles)
            {
                String relativePath = toResourcePath(recipeDirectory.relativize(path));
                resources.add(new RecipeResource(new ResourceLocation(namespace, withoutJsonExtension(relativePath)), path.toUri().toURL()));
            }
        }

        return loadResourcesWithItemTags(world, RecipeLoadingHelper.class, resources);
    }

    /**
     * Loads all recipes under {@code data/<namespace>/recipes} from a classpath folder or JAR.
     * The class is used to select the class loader that can see the mod's resources.
     *
     * @return the number of recipes loaded
     */
    public static int loadRecipes(World world, Class<?> modClass, String namespace) throws IOException
    {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(modClass, "modClass");
        Objects.requireNonNull(namespace, "namespace");
        ClassLoader classLoader = modClass.getClassLoader();
        if (classLoader == null)
        {
            classLoader = Thread.currentThread().getContextClassLoader();
        }
        if (classLoader == null)
        {
            throw new IllegalStateException("No class loader is available to find recipe resources");
        }

        String recipeRoot = "data/" + namespace + "/recipes";
        Enumeration<URL> roots = classLoader.getResources(recipeRoot);
        List<RecipeResource> resources = new ArrayList<>();
        while (roots.hasMoreElements())
        {
            addResourcesFromRoot(roots.nextElement(), recipeRoot, namespace, resources);
        }
        addResourcesFromClasspath(classLoader, recipeRoot, namespace, resources);
        if (resources.isEmpty())
        {
            throw new IOException("No recipe resources found at " + recipeRoot);
        }

        return loadResourcesWithItemTags(world, modClass, resources);
    }

    private static int loadResourcesWithItemTags(World world, Class<?> resourceClass,
                                                 List<RecipeResource> resources) throws IOException
    {
        synchronized (ItemTags.getCollection())
        {
            Map<ResourceLocation, Tag.Builder<Item>> previousTags = copyItemTags();
            try
            {
                loadItemTags(resourceClass, resources);
                return loadResources(world, resources);
            }
            finally
            {
                ItemTags.getCollection().registerAll(previousTags);
            }
        }
    }

    private static void addResourcesFromClasspath(ClassLoader classLoader, String recipeRoot, String namespace,
                                                  List<RecipeResource> resources) throws IOException
    {
        if (!(classLoader instanceof URLClassLoader))
        {
            return;
        }

        String entryPrefix = recipeRoot + "/";
        Set<ResourceLocation> recipeIds = new HashSet<>();
        for (RecipeResource resource : resources)
        {
            recipeIds.add(resource.id);
        }
        for (URL source : ((URLClassLoader) classLoader).getURLs())
        {
            if (!"file".equals(source.getProtocol()))
            {
                continue;
            }

            Path sourcePath;
            try
            {
                sourcePath = Paths.get(source.toURI());
            }
            catch (URISyntaxException e)
            {
                throw new IOException("Invalid classpath URL: " + source, e);
            }

            if (Files.isDirectory(sourcePath))
            {
                Path recipePath = sourcePath.resolve(recipeRoot);
                if (Files.isDirectory(recipePath))
                {
                    try (Stream<Path> paths = Files.walk(recipePath))
                    {
                        List<Path> recipeFiles = paths.filter(Files::isRegularFile)
                                .filter(RecipeLoadingHelper::isRecipeFile)
                                .sorted()
                                .collect(Collectors.toList());
                        for (Path path : recipeFiles)
                        {
                            String relativePath = toResourcePath(recipePath.relativize(path));
                            ResourceLocation recipeId = new ResourceLocation(namespace, withoutJsonExtension(relativePath));
                            if (recipeIds.add(recipeId))
                            {
                                resources.add(new RecipeResource(recipeId, path.toUri().toURL()));
                            }
                        }
                    }
                }
            }
            else if (Files.isRegularFile(sourcePath) && sourcePath.toString().endsWith(".jar"))
            {
                try (JarFile jarFile = new JarFile(sourcePath.toFile()))
                {
                    Enumeration<JarEntry> entries = jarFile.entries();
                    while (entries.hasMoreElements())
                    {
                        JarEntry entry = entries.nextElement();
                        String entryName = entry.getName();
                        if (entry.isDirectory() || !entryName.startsWith(entryPrefix))
                        {
                            continue;
                        }
                        String relativePath = entryName.substring(entryPrefix.length());
                        if (isRecipePath(relativePath))
                        {
                            ResourceLocation recipeId = new ResourceLocation(namespace, withoutJsonExtension(relativePath));
                            if (recipeIds.add(recipeId))
                            {
                                URL recipeUrl = new URL("jar:" + source.toExternalForm() + "!/" + entryName);
                                resources.add(new RecipeResource(recipeId, recipeUrl));
                            }
                        }
                    }
                }
            }
        }
    }

    private static void addResourcesFromRoot(URL root, String recipeRoot, String namespace,
                                             List<RecipeResource> resources) throws IOException
    {
        URLConnection connection = root.openConnection();
        if (connection instanceof JarURLConnection)
        {
            JarURLConnection jarConnection = (JarURLConnection) connection;
            jarConnection.setUseCaches(false);
            String entryPrefix = jarConnection.getEntryName();
            if (entryPrefix == null)
            {
                entryPrefix = recipeRoot;
            }
            if (!entryPrefix.endsWith("/"))
            {
                entryPrefix += "/";
            }

            try (JarFile jarFile = jarConnection.getJarFile())
            {
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements())
                {
                    JarEntry entry = entries.nextElement();
                    String entryName = entry.getName();
                    if (entry.isDirectory() || !entryName.startsWith(entryPrefix))
                    {
                        continue;
                    }
                    String relativePath = entryName.substring(entryPrefix.length());
                    if (isRecipePath(relativePath))
                    {
                        URL recipeUrl = new URL("jar:" + jarConnection.getJarFileURL().toExternalForm() + "!/" + entryName);
                        resources.add(new RecipeResource(new ResourceLocation(namespace, withoutJsonExtension(relativePath)), recipeUrl));
                    }
                }
            }
        }
        else if ("file".equals(root.getProtocol()))
        {
            try
            {
                Path rootPath = Paths.get(root.toURI());
                try (Stream<Path> paths = Files.walk(rootPath))
                {
                    List<Path> recipeFiles = paths.filter(Files::isRegularFile)
                            .filter(RecipeLoadingHelper::isRecipeFile)
                            .sorted()
                            .collect(Collectors.toList());
                    for (Path path : recipeFiles)
                    {
                        String relativePath = toResourcePath(rootPath.relativize(path));
                        resources.add(new RecipeResource(new ResourceLocation(namespace, withoutJsonExtension(relativePath)), path.toUri().toURL()));
                    }
                }
            }
            catch (URISyntaxException e)
            {
                throw new IOException("Invalid recipe resource URL: " + root, e);
            }
        }
        else
        {
            throw new IOException("Unsupported recipe resource URL: " + root);
        }
    }

    private static int loadResources(World world, List<RecipeResource> resources) throws IOException
    {
        List<IRecipe<?>> recipes = new ArrayList<>();
        for (RecipeResource resource : resources)
        {
            IRecipe<?> recipe;
            try (InputStream input = openStream(resource.url))
            {
                recipe = readRecipe(resource.id, input);
            }
            if (recipe != null)
            {
                recipes.add(recipe);
            }
        }

        if (!recipes.isEmpty())
        {
            world.getRecipeManager().func_223389_a(recipes);
        }
        return recipes.size();
    }

    private static void loadItemTags(Class<?> resourceClass, List<RecipeResource> recipeResources) throws IOException
    {
        ClassLoader classLoader = resourceClass.getClassLoader();
        if (classLoader == null)
        {
            classLoader = Thread.currentThread().getContextClassLoader();
        }
        if (classLoader == null)
        {
            throw new IllegalStateException("No class loader is available to find item tag resources");
        }

        Map<ResourceLocation, Tag.Builder<Item>> tagBuilders = copyItemTags();
        Set<ResourceLocation> referencedTags = new HashSet<>();
        for (RecipeResource recipeResource : recipeResources)
        {
            try (InputStream input = openStream(recipeResource.url);
                 InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8))
            {
                collectItemTagReferences(new JsonParser().parse(reader), referencedTags);
            }
            catch (JsonParseException | IllegalStateException e)
            {
                throw new IOException("Could not inspect recipe " + recipeResource.id + " for item tags", e);
            }
        }

        Set<ResourceLocation> visitedTags = new HashSet<>();
        for (ResourceLocation tagId : referencedTags)
        {
            loadItemTag(tagId, classLoader, tagBuilders, visitedTags);
        }

        if (!tagBuilders.isEmpty())
        {
            ItemTags.getCollection().registerAll(tagBuilders);
        }
    }

    private static Map<ResourceLocation, Tag.Builder<Item>> copyItemTags()
    {
        Map<ResourceLocation, Tag.Builder<Item>> tagBuilders = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, Tag<Item>> entry : ItemTags.getCollection().getTagMap().entrySet())
        {
            Tag.Builder<Item> builder = Tag.Builder.create();
            entry.getValue().getAllElements().forEach(builder::add);
            tagBuilders.put(entry.getKey(), builder);
        }
        return tagBuilders;
    }

    private static void collectItemTagReferences(JsonElement element, Set<ResourceLocation> referencedTags)
    {
        if (element.isJsonObject())
        {
            JsonObject object = element.getAsJsonObject();
            JsonElement tagElement = object.get("tag");
            if (tagElement != null && tagElement.isJsonPrimitive() && tagElement.getAsJsonPrimitive().isString())
            {
                referencedTags.add(new ResourceLocation(tagElement.getAsString()));
            }
            for (Map.Entry<String, JsonElement> entry : object.entrySet())
            {
                collectItemTagReferences(entry.getValue(), referencedTags);
            }
        }
        else if (element.isJsonArray())
        {
            JsonArray array = element.getAsJsonArray();
            for (JsonElement entry : array)
            {
                collectItemTagReferences(entry, referencedTags);
            }
        }
    }

    private static void loadItemTag(ResourceLocation tagId, ClassLoader classLoader,
                                    Map<ResourceLocation, Tag.Builder<Item>> tagBuilders,
                                    Set<ResourceLocation> visitedTags) throws IOException
    {
        if (!visitedTags.add(tagId))
        {
            return;
        }

        String tagPath = "data/" + tagId.getNamespace() + "/tags/items/" + tagId.getPath() + ".json";
        Enumeration<URL> resources = classLoader.getResources(tagPath);
        while (resources.hasMoreElements())
        {
            URL resource = resources.nextElement();
            JsonObject tagJson;
            try (InputStream input = openStream(resource);
                 InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8))
            {
                tagJson = new JsonParser().parse(reader).getAsJsonObject();
            }
            catch (JsonParseException | IllegalStateException e)
            {
                throw new IOException("Could not parse item tag " + tagId, e);
            }

            JsonArray values = tagJson.getAsJsonArray("values");
            if (values != null)
            {
                for (JsonElement value : values)
                {
                    if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString())
                    {
                        String entry = value.getAsString();
                        if (entry.startsWith("#"))
                        {
                            loadItemTag(new ResourceLocation(entry.substring(1)), classLoader, tagBuilders, visitedTags);
                        }
                    }
                }
            }

            Tag.Builder<Item> builder = tagBuilders.get(tagId);
            if (builder == null)
            {
                builder = Tag.Builder.create();
                tagBuilders.put(tagId, builder);
            }
            builder.fromJson(Registry.ITEM::getValue, tagJson);
        }
    }

    private static IRecipe<?> readRecipe(ResourceLocation recipeId, InputStream input) throws IOException
    {
        try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8))
        {
            if (CraftingHelper.getID(VanillaIngredientSerializer.INSTANCE) == null)
            {
                CraftingHelper.register(new ResourceLocation("minecraft", "item"), VanillaIngredientSerializer.INSTANCE);
            }

            JsonObject recipeJson = new JsonParser().parse(reader).getAsJsonObject();
            if (!CraftingHelper.processConditions(recipeJson, "conditions"))
            {
                return null;
            }
            return RecipeManager.deserializeRecipe(recipeId, recipeJson);
        }
        catch (JsonParseException | IllegalStateException e)
        {
            throw new IOException("Could not parse recipe " + recipeId, e);
        }
    }

    private static InputStream openStream(URL url) throws IOException
    {
        URLConnection connection = url.openConnection();
        connection.setUseCaches(false);
        return connection.getInputStream();
    }

    private static boolean isRecipeFile(Path path)
    {
        return isRecipePath(path.getFileName().toString());
    }

    private static boolean isRecipePath(String path)
    {
        return path.endsWith(".json") && !path.substring(path.lastIndexOf('/') + 1).startsWith("_");
    }

    private static String withoutJsonExtension(String path)
    {
        return path.substring(0, path.length() - ".json".length());
    }

    private static String toResourcePath(Path path)
    {
        return path.toString().replace('\\', '/');
    }

    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    private static class RecipeResource
    {
        private final ResourceLocation id;
        private final URL url;
    }
}