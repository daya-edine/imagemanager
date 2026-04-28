package com.imagemanager.dao;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.imagemanager.model.ImageLibrary;
import com.imagemanager.model.ImageModel;

import java.io.File;
import java.io.IOException;


public class MetadataDAO {

    private static final String DEFAULT_FILE = "library_metadata.json";
    private final ObjectMapper mapper;
    private final File metadataFile;

    public MetadataDAO() {
        this(new File(DEFAULT_FILE));
    }

    public MetadataDAO(File file) {
        this.metadataFile = file;
        this.mapper = new ObjectMapper();

        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }


    public void save(ImageLibrary library) throws IOException {
        LibraryMetadata metadata = new LibraryMetadata();

        for (ImageModel img : library.getImages()) {
            LibraryMetadata.ImageMetadata imgMeta = new LibraryMetadata.ImageMetadata(
                img.getFileName(),
                img.getTags(),
                img.getAppliedFilters()
            );
            metadata.getImages().add(imgMeta);
        }


        mapper.writeValue(metadataFile, metadata);
        System.out.println("✅ Métadonnées sauvegardées dans : " + metadataFile.getAbsolutePath());
    }


    public LibraryMetadata load() {
        if (!metadataFile.exists()) {
            System.out.println("ℹ️ Pas de fichier de métadonnées trouvé, démarrage à zéro.");
            return new LibraryMetadata();
        }

        try {

            return mapper.readValue(metadataFile, LibraryMetadata.class);
        } catch (IOException e) {
            System.err.println("⚠️ Erreur lors du chargement des métadonnées : " + e.getMessage());
            return new LibraryMetadata();
        }
    }


    public void applyMetadata(ImageLibrary library, LibraryMetadata metadata) {
        for (LibraryMetadata.ImageMetadata imgMeta : metadata.getImages()) {
            // Retrouver l'image dans la bibliothèque par nom de fichier
            library.getImages().stream()
                .filter(img -> img.getFileName().equals(imgMeta.getFilename()))
                .findFirst()
                .ifPresent(img -> {
                    img.setTags(imgMeta.getTags());
                    img.setAppliedFilters(imgMeta.getFilters());
                });
        }
    }

    public File getMetadataFile() {
        return metadataFile;
    }
}
