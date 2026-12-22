USE rental_lancar_jaya;

-- Akun uji sintetis (password contoh di-hash SHA-256, bukan kredensial asli)
INSERT INTO pengguna (username, password_hash, nama_lengkap, peran) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Admin Lancar Jaya', 'ADMIN'),
('petugas', 'e64b78fc3bc91bcbc7dc232ba3ec59ca141a7e7b1b3d0d5a4b4a7b5c6e7f8a9b', 'Petugas Rental', 'PETUGAS');

-- Jenis kendaraan & tarif denda keterlambatan per hari
INSERT INTO jenis_kendaraan (nama_jenis, denda_per_hari) VALUES
('Mobil', 150000),
('Motor', 50000);

-- Data pelanggan uji
INSERT INTO pelanggan (nik, nama_pelanggan, no_hp, alamat) VALUES
('3204010101010001', 'Budi Santoso', '081234567890', 'Jl. Merdeka No. 10, Bandung'),
('3204010202020002', 'Siti Aminah', '081298765432', 'Jl. Setiabudi No. 45, Bandung');

-- Data kendaraan uji (Mobil & Motor)
INSERT INTO kendaraan (id_jenis, plat_nomor, merk_tipe, tarif_per_hari, kilometer, status) VALUES
(1, 'D 1234 ABC', 'Toyota Avanza 1.5 G', 350000, 12000, 'TERSEDIA'),
(1, 'D 5678 DEF', 'Honda Brio RS', 300000, 8500, 'TERSEDIA'),
(2, 'D 9012 GHI', 'Honda Vario 160', 100000, 4200, 'TERSEDIA');