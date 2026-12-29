package AE;

import AE.Math.Matrix;

public final class AEResourceManager {
   private static int[] textureIds;
   private static ITexture[] textures;
   private static String[] texturePaths;
   private static boolean[] loadedTextures;
   private static int[] meshIds;
   private static AbstractMesh[] meshes;
   private static int[] radii_;
   private static String[] meshPaths;
   private static boolean[] loadedMeshes;
   private static int[] meshsTextureIds;

   public static void addTextureResource(int var0, String var1) {
      if (texturePaths == null) {
         (texturePaths = new String[1])[0] = var1;
         textures = new ITexture[1];
         (textureIds = new int[1])[0] = var0;
         (loadedTextures = new boolean[1])[0] = false;
      } else {
         String[] var2 = new String[texturePaths.length + 1];
         System.arraycopy(texturePaths, 0, var2, 0, texturePaths.length);
         var2[texturePaths.length] = var1;
         texturePaths = var2;
         ITexture[] var3 = new ITexture[textures.length + 1];
         System.arraycopy(textures, 0, var3, 0, textures.length);
         textures = var3;
         int[] var4 = new int[textureIds.length + 1];
         System.arraycopy(textureIds, 0, var4, 0, textureIds.length);
         var4[textureIds.length] = var0;
         textureIds = var4;
         boolean[] var5 = new boolean[loadedTextures.length + 1];
         System.arraycopy(loadedTextures, 0, var5, 0, loadedTextures.length);
         var5[loadedTextures.length] = false;
         loadedTextures = var5;
      }
   }

   public static void addGeometryResource(int var0, String var1, int var2, int var3) {
      if (meshPaths == null) {
         (meshPaths = new String[1])[0] = var1;
         (radii_ = new int[1])[0] = var2;
         meshes = new AbstractMesh[1];
         (meshIds = new int[1])[0] = var0;
         (loadedMeshes = new boolean[1])[0] = false;
         (meshsTextureIds = new int[1])[0] = var3;
      } else {
         String[] var4 = new String[meshPaths.length + 1];
         System.arraycopy(meshPaths, 0, var4, 0, meshPaths.length);
         var4[meshPaths.length] = var1;
         meshPaths = var4;
         int[] var7 = new int[radii_.length + 1];
         System.arraycopy(radii_, 0, var7, 0, radii_.length);
         var7[radii_.length] = var2;
         radii_ = var7;
         AbstractMesh[] var8 = new AbstractMesh[meshes.length + 1];
         System.arraycopy(meshes, 0, var8, 0, meshes.length);
         meshes = var8;
         int[] var9 = new int[meshIds.length + 1];
         System.arraycopy(meshIds, 0, var9, 0, meshIds.length);
         var9[meshIds.length] = var0;
         meshIds = var9;
         boolean[] var5 = new boolean[loadedMeshes.length + 1];
         System.arraycopy(loadedMeshes, 0, var5, 0, loadedMeshes.length);
         var5[loadedMeshes.length] = false;
         loadedMeshes = var5;
         int[] var6 = new int[meshsTextureIds.length + 1];
         System.arraycopy(meshsTextureIds, 0, var6, 0, meshsTextureIds.length);
         var6[meshsTextureIds.length] = var3;
         meshsTextureIds = var6;
      }
   }

   public static void addSkyboxResource(int var0, String var1, int var2) {
      addGeometryResource(9991, var1, -1, 0);
   }

   public static ITexture getTextureResource(int var0) {
      for (int var1 = 0; var1 < textureIds.length; var1++) {
         if (var0 == textureIds[var1]) {
            loadedTextures[var1] = true;
            if (textures[var1] == null) {
               String[] var2 = new String[]{texturePaths[var1]};
               return textures[var1] = new V3Texture(var2);
            }

            return textures[var1];
         }
      }

      return null;
   }

   public static AbstractMesh getGeometryResource(int var0) {
      for (int var1 = 0; var1 < meshIds.length; var1++) {
         if (var0 == meshIds[var1]) {
            loadedMeshes[var1] = true;
            if (meshes[var1] == null) {
               if (radii_[var1] == -1) {
                  int var10002 = meshIds[var1];
                  String var2 = meshPaths[var1];
                  var0 = var10002;
                  meshes[var1] = new BackGroundMesh(var0, var2);
               } else {
                  int var7 = meshIds[var1];
                  String var10003 = meshPaths[var1];
                  int var3 = radii_[var1];
                  String var6 = var10003;
                  var0 = var7;
                  meshes[var1] = new V3Mesh(var0, var6, var3);
               }

               if (meshes[var1] != null && meshsTextureIds[var1] != -2147483648) {
                  meshes[var1].setTexture(getTextureResource(meshsTextureIds[var1]));
               }

               return meshes[var1];
            }

            return (AbstractMesh)meshes[var1].clone();
         }
      }

      System.out.println("ERROR | AEResourceManager.getGeometryResource(" + var0 + ") not found !");
      return null;
   }

   public static void releaseTextures() {
      releaseGeometry();

      for (int var0 = 0; var0 < textures.length; var0++) {
         if (textures[var0] != null) {
            textures[var0].OnRelease();
            textures[var0] = null;
         }
      }
   }

   public static void releaseGeometry() {
      for (int var0 = 0; var0 < meshes.length; var0++) {
         if (meshes[var0] != null) {
            meshes[var0].OnRelease();
            meshes[var0] = null;
         }
      }
   }

   public static void initGeometryTranforms() {
      for (int var0 = 0; var0 < meshes.length; var0++) {
         if (meshes[var0] != null) {
            meshes[var0].setTransform(new Matrix());
         }
      }
   }
}
