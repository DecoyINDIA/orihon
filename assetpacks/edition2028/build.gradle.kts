plugins { id("com.android.asset-pack") }

assetPack {
    packName.set("edition_2028")
    dynamicDelivery { deliveryType.set("install-time") }
}

// AssetPack 9.4 exposes its conventional src/main/assets directory. Generate it from
// the single approved-content source, rather than maintain a second copy in git.
val stageAssets = tasks.register<Sync>("stageAssets") {
    from(rootProject.file("content/production"))
    from(layout.projectDirectory.file("pack_info.json"))
    into(layout.projectDirectory.dir("src/main/assets"))
}
tasks.named("generateAssetPackManifest").configure { dependsOn(stageAssets) }
configurations.named("packElements").configure {
    outgoing.artifacts.clear()
}
artifacts.add("packElements", layout.projectDirectory.dir("src/main/assets")) { builtBy(stageAssets) }
