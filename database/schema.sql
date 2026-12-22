CREATE DATABASE IF NOT EXISTS rental_lancar_jaya;
USE rental_lancar_jaya;

CREATE TABLE pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    peran ENUM('ADMIN', 'PETUGAS') NOT NULL
);

CREATE TABLE jenis_kendaraan (
    id_jenis INT AUTO_INCREMENT PRIMARY KEY,
    nama_jenis VARCHAR(50) NOT NULL UNIQUE,
    denda_per_hari DOUBLE NOT NULL
);

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nik VARCHAR(20) NOT NULL UNIQUE,
    nama_pelanggan VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    alamat TEXT
);

CREATE TABLE kendaraan (
    id_kendaraan INT AUTO_INCREMENT PRIMARY KEY,
    id_jenis INT NOT NULL,
    plat_nomor VARCHAR(15) NOT NULL UNIQUE,
    merk_tipe VARCHAR(100) NOT NULL,
    tarif_per_hari DOUBLE NOT NULL,
    kilometer INT NOT NULL DEFAULT 0,
    status ENUM('TERSEDIA', 'DIBOOKING', 'DISEWA', 'PERAWATAN') NOT NULL DEFAULT 'TERSEDIA',
    CONSTRAINT fk_kendaraan_jenis FOREIGN KEY (id_jenis) REFERENCES jenis_kendaraan(id_jenis)
);

CREATE TABLE booking (
    id_booking INT AUTO_INCREMENT PRIMARY KEY,
    id_pelanggan INT NOT NULL,
    id_kendaraan INT NOT NULL,
    id_pengguna INT NOT NULL,
    tgl_mulai DATE NOT NULL,
    tgl_selesai DATE NOT NULL,
    total_estimasi DOUBLE NOT NULL,
    status_booking ENUM('AKTIF', 'SELESAI', 'BATAL') NOT NULL DEFAULT 'AKTIF',
    CONSTRAINT fk_booking_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
    CONSTRAINT fk_booking_kendaraan FOREIGN KEY (id_kendaraan) REFERENCES kendaraan(id_kendaraan),
    CONSTRAINT fk_booking_pengguna FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);

CREATE TABLE serah_terima (
    id_serah INT AUTO_INCREMENT PRIMARY KEY,
    id_booking INT NOT NULL UNIQUE,
    tgl_serah DATE NOT NULL,
    km_awal INT NOT NULL,
    kondisi_awal VARCHAR(255) NOT NULL,
    CONSTRAINT fk_serah_booking FOREIGN KEY (id_booking) REFERENCES booking(id_booking)
);

CREATE TABLE pengembalian (
    id_kembali INT AUTO_INCREMENT PRIMARY KEY,
    id_booking INT NOT NULL UNIQUE,
    tgl_kembali_aktual DATE NOT NULL,
    km_akhir INT NOT NULL,
    kondisi_akhir VARCHAR(255) NOT NULL,
    hari_terlambat INT NOT NULL DEFAULT 0,
    total_denda DOUBLE NOT NULL DEFAULT 0,
    status_bayar ENUM('BELUM', 'LUNAS') NOT NULL DEFAULT 'LUNAS',
    CONSTRAINT fk_kembali_booking FOREIGN KEY (id_booking) REFERENCES booking(id_booking)
);

CREATE TABLE denda (
    id_denda INT AUTO_INCREMENT PRIMARY KEY,
    id_kembali INT NOT NULL,
    jenis_denda VARCHAR(50) NOT NULL,
    nominal DOUBLE NOT NULL,
    keterangan VARCHAR(255),
    CONSTRAINT fk_denda_kembali FOREIGN KEY (id_kembali) REFERENCES pengembalian(id_kembali)
);

CREATE TABLE perawatan (
    id_perawatan INT AUTO_INCREMENT PRIMARY KEY,
    id_kendaraan INT NOT NULL,
    tgl_mulai DATE NOT NULL,
    tgl_selesai DATE,
    deskripsi VARCHAR(255) NOT NULL,
    biaya DOUBLE NOT NULL DEFAULT 0,
    status_servis ENUM('BERJALAN', 'SELESAI') NOT NULL DEFAULT 'BERJALAN',
    CONSTRAINT fk_perawatan_kendaraan FOREIGN KEY (id_kendaraan) REFERENCES kendaraan(id_kendaraan)
);