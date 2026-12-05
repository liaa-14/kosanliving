package com.mycompany.smartliving.view;

import com.mycompany.smartliving.controller.KostController;
import com.mycompany.smartliving.model.DataKost;
import com.mycompany.smartliving.model.Kamar;
import com.mycompany.smartliving.model.Transaksi;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Tampilan GUI (JavaFX) dari SmartKost. Kelas ini hanya mengatur tampilan,
 * semua proses data dan validasi diserahkan ke {@link KostController}.
 */
public class SmartLivingApp extends Application {

    private static final int LEBAR_JENDELA = 700;
    private static final int TINGGI_JENDELA = 520;
    private static final int JARAK_UMUM = 10;
    private static final int PADDING_UTAMA = 15;
    private static final int PADDING_TAB = 10;
    private static final int PADDING_FORM = 20;
    private static final int JARAK_FORM = 12;
    private static final String STYLE_JUDUL = "-fx-font-size: 22px; -fx-font-weight: bold;";

    // lebar kolom tabel
    private static final int LEBAR_SEMPIT = 80;
    private static final int LEBAR_SEDANG = 120;
    private static final int LEBAR_LEBAR = 150;

    private final KostController controller = new KostController();

    // data untuk tabel
    private final ObservableList<Kamar> itemKamar = FXCollections.observableArrayList();
    private final ObservableList<Transaksi> itemRiwayat = FXCollections.observableArrayList();

    private ComboBox<String> cbFilter;

    /**
     * Menyusun jendela utama dan menampilkannya.
     *
     * @param stage jendela utama dari JavaFX
     */
    @Override
    public void start(Stage stage) {
        controller.siapkanDataAwal();

        // ===== TAHAP 1: layout & form =====
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().addAll(
                new Tab("Daftar Kamar", buatTabKamar()),
                new Tab("Pembayaran Awal", buatTabPembayaran()),
                new Tab("Pelunasan", buatTabPelunasan()),
                new Tab("Riwayat", buatTabRiwayat()));

        Label judul = new Label("SMARTKOST");
        judul.setStyle(STYLE_JUDUL);
        VBox root = new VBox(JARAK_UMUM, judul, tabPane);
        root.setPadding(new Insets(PADDING_UTAMA));

        refreshKamar();
        refreshRiwayat();

        stage.setTitle("SmartLiving - Manajemen Kost");
        stage.setScene(new Scene(root, LEBAR_JENDELA, TINGGI_JENDELA));
        stage.show();
    }

    // ---------- Tab 1: daftar kamar ----------
    private VBox buatTabKamar() {
        cbFilter = new ComboBox<>(FXCollections.observableArrayList(
                KostController.FILTER_SEMUA, KostController.FILTER_KOSONG, KostController.FILTER_FULL));
        cbFilter.setValue(KostController.FILTER_SEMUA);
        // TAHAP 2: event handling pada ComboBox
        cbFilter.setOnAction(e -> refreshKamar());

        HBox barisFilter = new HBox(JARAK_UMUM, new Label("Tampilkan:"), cbFilter);
        barisFilter.setAlignment(Pos.CENTER_LEFT);

        TableView<Kamar> tabel = new TableView<>(itemKamar);
        tabel.getColumns().add(kolom("Kamar", LEBAR_SEMPIT, k -> k.getNomor()));
        tabel.getColumns().add(kolom("Harga", LEBAR_SEDANG, k -> DataKost.rupiah(k.getHarga())));
        tabel.getColumns().add(kolom("Status", LEBAR_SEMPIT, k -> k.getStatus()));
        tabel.getColumns().add(kolom("Penghuni", LEBAR_LEBAR, k -> k.getNamaPenghuni()));
        tabel.getColumns().add(kolom("Sisa Tagihan", LEBAR_SEDANG,
                k -> k.isTerisi() ? DataKost.rupiah(k.getSisaTagihan()) : "-"));

        VBox box = new VBox(JARAK_UMUM, barisFilter, tabel);
        box.setPadding(new Insets(PADDING_TAB));
        return box;
    }

    // ---------- Tab 2: pembayaran awal ----------
    private GridPane buatTabPembayaran() {
        TextField tfKamar = new TextField();
        tfKamar.setPromptText("contoh: 101");
        TextField tfNama = new TextField();
        TextField tfHp = new TextField();
        TextField tfBayar = new TextField();
        tfBayar.setPromptText("contoh: 500000");
        Button btnSimpan = new Button("Simpan Pembayaran");

        GridPane grid = buatGrid();
        grid.add(new Label("Nomor kamar"), 0, 0);
        grid.add(tfKamar, 1, 0);
        grid.add(new Label("Nama penghuni"), 0, 1);
        grid.add(tfNama, 1, 1);
        grid.add(new Label("Nomor HP"), 0, 2);
        grid.add(tfHp, 1, 2);
        grid.add(new Label("Jumlah bayar (Rp)"), 0, 3);
        grid.add(tfBayar, 1, 3);
        grid.add(btnSimpan, 1, 4);

        // TAHAP 2: tombol -> ambil teks -> kirim ke controller
        btnSimpan.setOnAction(e -> simpanPembayaranAwal(tfKamar, tfNama, tfHp, tfBayar));
        return grid;
    }

    // ---------- Tab 3: pelunasan ----------
    private GridPane buatTabPelunasan() {
        TextField tfKamar = new TextField();
        tfKamar.setPromptText("contoh: 101");
        TextField tfBayar = new TextField();
        tfBayar.setPromptText("contoh: 300000");
        Button btnBayar = new Button("Bayar Pelunasan");

        GridPane grid = buatGrid();
        grid.add(new Label("Nomor kamar"), 0, 0);
        grid.add(tfKamar, 1, 0);
        grid.add(new Label("Jumlah bayar (Rp)"), 0, 1);
        grid.add(tfBayar, 1, 1);
        grid.add(btnBayar, 1, 2);

        btnBayar.setOnAction(e -> simpanPelunasan(tfKamar, tfBayar));
        return grid;
    }

    // ---------- Tab 4: riwayat ----------
    private VBox buatTabRiwayat() {
        TableView<Transaksi> tabel = new TableView<>(itemRiwayat);
        tabel.setPlaceholder(new Label("Belum ada transaksi"));
        tabel.getColumns().add(kolom("ID", LEBAR_SEMPIT, t -> t.getIdTransaksi()));
        tabel.getColumns().add(kolom("Tanggal", LEBAR_SEDANG, t -> t.getTanggal()));
        tabel.getColumns().add(kolom("Jenis", LEBAR_LEBAR, t -> t.getJenis()));
        tabel.getColumns().add(kolom("Kamar", LEBAR_SEMPIT, t -> t.getKamar().getNomor()));
        tabel.getColumns().add(kolom("Nominal", LEBAR_SEDANG, t -> DataKost.rupiah(t.getNominal())));

        VBox box = new VBox(tabel);
        box.setPadding(new Insets(PADDING_TAB));
        return box;
    }

    // ---------- event handler ----------
    private void simpanPembayaranAwal(TextField tfKamar, TextField tfNama, TextField tfHp, TextField tfBayar) {
        // TAHAP 3: validasi input ada di controller, kalau salah akan melempar exception
        try {
            boolean berhasil = controller.bayarAwal(tfKamar.getText(), tfNama.getText(),
                    tfHp.getText(), tfBayar.getText());
            if (berhasil) {
                kosongkan(tfKamar, tfNama, tfHp, tfBayar);
            }
            tampilkanHasil(berhasil);
        } catch (IllegalArgumentException ex) {
            tampilAlert(AlertType.WARNING, "Input tidak valid", ex.getMessage());
        }
    }

    private void simpanPelunasan(TextField tfKamar, TextField tfBayar) {
        try {
            boolean berhasil = controller.lunasi(tfKamar.getText(), tfBayar.getText());
            if (berhasil) {
                kosongkan(tfKamar, tfBayar);
            }
            tampilkanHasil(berhasil);
        } catch (IllegalArgumentException ex) {
            tampilAlert(AlertType.WARNING, "Input tidak valid", ex.getMessage());
        }
    }

    private void tampilkanHasil(boolean berhasil) {
        if (berhasil) {
            tampilAlert(AlertType.INFORMATION, "Berhasil", controller.getPesan());
            refreshKamar();
            refreshRiwayat();
        } else {
            tampilAlert(AlertType.ERROR, "Gagal", controller.getPesan());
        }
    }

    // ---------- helper ----------
    private GridPane buatGrid() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(PADDING_FORM));
        grid.setHgap(JARAK_FORM);
        grid.setVgap(JARAK_FORM);
        return grid;
    }

    private <T> TableColumn<T, String> kolom(String judul, int lebar, Function<T, String> isi) {
        TableColumn<T, String> kol = new TableColumn<>(judul);
        kol.setPrefWidth(lebar);
        kol.setCellValueFactory(cell -> new SimpleStringProperty(isi.apply(cell.getValue())));
        return kol;
    }

    private void kosongkan(TextField... isian) {
        for (TextField tf : isian) {
            tf.clear();
        }
    }

    private void tampilAlert(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    private void refreshKamar() {
        String filter = cbFilter == null ? KostController.FILTER_SEMUA : cbFilter.getValue();
        itemKamar.setAll(controller.ambilKamar(filter));
    }

    private void refreshRiwayat() {
        itemRiwayat.setAll(controller.ambilRiwayat());
    }

    /**
     * Menjalankan aplikasi JavaFX.
     *
     * @param args argumen command line (tidak dipakai)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
