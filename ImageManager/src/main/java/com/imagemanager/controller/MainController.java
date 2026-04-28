package com.imagemanager.controller;

import com.imagemanager.filter.*;
import com.imagemanager.model.ImageModel;
import com.imagemanager.service.ImageService;
import com.imagemanager.transform.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;


public class MainController implements Initializable {


    @FXML private ImageView imageView;
    @FXML private Label lblNoImage;
    @FXML private Label lblStatus;
    @FXML private Label lblImageName;
    @FXML private Label lblImageSize;
    @FXML private Label lblFilters;

    @FXML private ListView<String> listImages;
    @FXML private ListView<String> listAllTags;
    @FXML private FlowPane tagContainer;

    @FXML private TextField txtSearch;
    @FXML private TextField txtNewTag;
    @FXML private PasswordField txtPassword;

    @FXML private Button btnSave;
    @FXML private Button btnReset;


    private final ImageService service = new ImageService();


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Configuration de l'ImageView
        imageView.setVisible(false);
        imageView.setPreserveRatio(true);

        // La ListView affiche les noms des images
        listImages.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        setStatus("Prêt. Ouvrez une image pour commencer.");
    }


    @FXML
    private void handleOpen() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sélectionner une image");

        // Filtres d'extension
        chooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
            new FileChooser.ExtensionFilter("PNG", "*.png"),
            new FileChooser.ExtensionFilter("JPEG", "*.jpg", "*.jpeg"),
            new FileChooser.ExtensionFilter("Tous les fichiers", "*.*")
        );

        // showOpenDialog() bloque jusqu'à la sélection ou l'annulation
        File file = chooser.showOpenDialog(getStage());

        if (file != null) {
            ImageModel model = service.loadImage(file);
            displayImage(service.getCurrentDisplayedImage());
            addToLibraryList(model.getFileName());
            updateImageInfo(model);
            refreshTagDisplay();
            enableButtons();
            setStatus("Image chargée : " + model.getFileName());
        }
    }


    @FXML
    private void handleSave() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sauvegarder l'image");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("PNG", "*.png")
        );
        chooser.setInitialFileName("image_modifiee.png");

        File file = chooser.showSaveDialog(getStage());
        if (file != null) {
            try {
                service.saveCurrentImage(file);
                setStatus("Image sauvegardée : " + file.getName());
            } catch (IOException e) {
                showError("Erreur de sauvegarde", e.getMessage());
            }
        }
    }


    @FXML
    private void handleGreyscale() {
        applyFilter(new GreyscaleFilter());
    }

    @FXML
    private void handleSepia() {
        applyFilter(new SepiaFilter());
    }

    @FXML
    private void handleRGBSwap() {
        applyFilter(new RGBSwapFilter());
    }

    @FXML
    private void handlePrewitt() {
        applyFilter(new PrewittFilter());
    }


    private void applyFilter(ImageFilter filter) {
        if (service.getCurrentImage() == null) {
            setStatus("⚠️ Aucune image chargée !");
            return;
        }

        setStatus("Application du filtre : " + filter.getName() + " ...");
        Image result = service.applyFilter(filter);
        displayImage(result);
        updateFiltersLabel();
        setStatus("✅ Filtre appliqué : " + filter.getName());
    }



    @FXML
    private void handleRotation() {
        applyTransform(new RotationTransform());
    }

    @FXML
    private void handleHSymmetry() {
        applyTransform(new HorizontalSymmetryTransform());
    }

    @FXML
    private void handleVSymmetry() {
        applyTransform(new VerticalSymmetryTransform());
    }

    private void applyTransform(ImageTransform transform) {
        if (service.getCurrentImage() == null) {
            setStatus("⚠️ Aucune image chargée !");
            return;
        }

        Image result = service.applyTransform(transform);
        displayImage(result);
        updateFiltersLabel();
        setStatus("✅ Transformation : " + transform.getName());
    }


    @FXML
    private void handleReset() {
        if (service.getCurrentImage() == null) return;

        Image original = service.resetImage();
        displayImage(original);
        updateFiltersLabel();
        setStatus("↺ Image réinitialisée.");
    }

    // ===================================================
    // GESTION DES TAGS
    // ===================================================


    @FXML
    private void handleAddTag() {
        String tag = txtNewTag.getText().trim();
        if (tag.isEmpty()) return;
        if (service.getCurrentImage() == null) {
            setStatus("⚠️ Aucune image sélectionnée.");
            return;
        }

        service.addTag(tag);
        txtNewTag.clear();
        refreshTagDisplay();
        refreshAllTagsList();
        setStatus("🏷 Tag ajouté : " + tag);
    }


    private void refreshTagDisplay() {
        tagContainer.getChildren().clear();

        if (service.getCurrentImage() == null) return;

        for (String tag : service.getCurrentTags()) {
            Label chip = new Label("🏷 " + tag + "  ✕");
            chip.getStyleClass().add("tag-chip");

            // Clic sur le chip = suppression du tag
            final String tagName = tag;
            chip.setOnMouseClicked(e -> {
                service.removeTag(tagName);
                refreshTagDisplay();
                refreshAllTagsList();
                setStatus("🗑 Tag supprimé : " + tagName);
            });

            tagContainer.getChildren().add(chip);
        }
    }


    private void refreshAllTagsList() {
        listAllTags.getItems().setAll(service.getAllTags());
    }


    @FXML
    private void handleTagClicked() {
        String selected = listAllTags.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtSearch.setText(selected);
            handleSearch();
        }
    }


    @FXML
    private void handleSearch() {
        String tag = txtSearch.getText().trim();
        if (tag.isEmpty()) return;

        List<ImageModel> results = service.searchByTag(tag);
        listImages.getItems().clear();

        if (results.isEmpty()) {
            setStatus("🔍 Aucune image trouvée pour le tag : " + tag);
        } else {
            results.forEach(img -> listImages.getItems().add(img.getFileName()));
            setStatus("🔍 " + results.size() + " image(s) trouvée(s) pour : " + tag);
        }
    }

    @FXML
    private void handleShowAll() {
        listImages.getItems().clear();
        service.getLibrary().getImages()
               .forEach(img -> listImages.getItems().add(img.getFileName()));
        txtSearch.clear();
        setStatus("Affichage de toutes les images (" + service.getLibrary().size() + ")");
    }


    @FXML
    private void handleImageSelected() {
        String selected = listImages.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        // Retrouver l'ImageModel correspondant
        service.getLibrary().getImages().stream()
            .filter(img -> img.getFileName().equals(selected))
            .findFirst()
            .ifPresent(model -> {
                service.setCurrentImage(model);
                displayImage(service.getCurrentDisplayedImage());
                updateImageInfo(model);
                refreshTagDisplay();
                updateFiltersLabel();
                setStatus("Image sélectionnée : " + model.getFileName());
            });
    }


    @FXML
    private void handleEncrypt() {
        String password = txtPassword.getText();

        if (password.isEmpty()) {
            showError("Mot de passe requis", "Veuillez entrer un mot de passe pour chiffrer.");
            return;
        }

        if (service.getCurrentImage() == null) {
            setStatus("⚠️ Aucune image chargée.");
            return;
        }

        // Confirmation avant de modifier l'original
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation de chiffrement");
        confirm.setHeaderText("Chiffrement de l'image");
        confirm.setContentText("⚠️ Cette opération modifie l'image originale.\n" +
                               "Conservez votre mot de passe, il n'est pas sauvegardé !\n\n" +
                               "Continuer ?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Image encrypted = service.encryptImage(password);
            displayImage(encrypted);
            txtPassword.clear();
            updateFiltersLabel();
            setStatus("🔐 Image chiffrée avec succès !");
        }
    }

    @FXML
    private void handleDecrypt() {
        String password = txtPassword.getText();

        if (password.isEmpty()) {
            showError("Mot de passe requis", "Veuillez entrer le mot de passe de déchiffrement.");
            return;
        }

        if (service.getCurrentImage() == null) {
            setStatus("⚠️ Aucune image chargée.");
            return;
        }

        Image decrypted = service.decryptImage(password);
        displayImage(decrypted);
        txtPassword.clear();
        setStatus("🔓 Tentative de déchiffrement effectuée.");
    }



    @FXML
    private void handleSaveMetadata() {
        try {
            service.saveMetadata();
            setStatus("✅ Métadonnées sauvegardées en JSON !");
        } catch (IOException e) {
            showError("Erreur de sauvegarde", e.getMessage());
        }
    }

    @FXML
    private void handleLoadMetadata() {
        service.loadMetadata();
        refreshTagDisplay();
        refreshAllTagsList();
        setStatus("✅ Métadonnées chargées depuis JSON !");
    }




    private void displayImage(Image image) {
        if (image == null) return;
        imageView.setImage(image);
        imageView.setVisible(true);
        lblNoImage.setVisible(false);
    }


    private void addToLibraryList(String filename) {
        if (!listImages.getItems().contains(filename)) {
            listImages.getItems().add(filename);
        }
        listImages.getSelectionModel().select(filename);
    }


    private void updateImageInfo(ImageModel model) {
        lblImageName.setText("📄 " + model.getFileName());
        lblImageSize.setText(
            "📐 " + (int) model.getImage().getWidth()
            + " × " + (int) model.getImage().getHeight() + " px"
        );
        updateFiltersLabel();
    }


    private void updateFiltersLabel() {
        if (service.getCurrentImage() == null) return;
        List<String> filters = service.getCurrentImage().getAppliedFilters();
        if (filters.isEmpty()) {
            lblFilters.setText("Aucun filtre");
        } else {
            lblFilters.setText("Filtres : " + String.join(" → ", filters));
        }
    }


    private void enableButtons() {
        btnSave.setDisable(false);
        btnReset.setDisable(false);
    }


    private void setStatus(String message) {
        lblStatus.setText(message);
    }


    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    private Stage getStage() {
        return (Stage) imageView.getScene().getWindow();
    }
}
