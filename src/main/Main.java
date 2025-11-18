package main;

import config.*;
import java.util.Scanner;
import java.util.List;
import java.util.Map;
import java.util.Collections; 
import java.util.InputMismatchException;
public class Main {
    
         private static final config db = new config();
    private static final Scanner sc = new Scanner(System.in);

    
   private static String hashPassword(String password) {
    try {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        byte[] hashedBytes = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hashedBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    } catch (java.security.NoSuchAlgorithmException e) {
        throw new RuntimeException("Error hashing password: " + e.getMessage());
    }
}
    

    private static void viewUsers() {
        System.out.println("\n--- VIEW USERS ---");
        String usersQuery = "SELECT user_id, name, email, user_type, preferences, genre FROM tbl_user";
        String[] usersHeaders = {"ID", "Name", "Email", "Type", "Preferences", "Genre"};
        String[] usersColumns = {"user_id", "name", "email", "user_type", "preferences", "genre"};
        try {
            db.viewRecords(usersQuery, usersHeaders, usersColumns);
            System.out.println("✅ All users displayed.");
        } catch (Exception e) {
            System.err.println("❌ Error viewing users: " + e.getMessage());
        }
    }

    private static void managePendingUsers() {
        System.out.println("\n--- PENDING USER APPROVAL ---");

        String pendingQuery = "SELECT user_id, email, user_type, u_status FROM tbl_user WHERE u_status = 'Pending'";
        String[] pendingHeaders = {"ID", "Email", "Type", "Status"};
        String[] pendingColumns = {"user_id", "email", "user_type", "u_status"};

        try {
            db.viewRecords(pendingQuery, pendingHeaders, pendingColumns);
        } catch (Exception e) {
            System.err.println("❌ Error viewing pending users: " + e.getMessage());
            return;
        }

        System.out.print("Enter User ID to APPROVE (or 0 to cancel): ");

        if (!sc.hasNextInt()) {
            System.out.println("❌ Invalid input.");
            sc.next();
            sc.nextLine();
            return;
        }

        int userIdToApprove = sc.nextInt();
        sc.nextLine(); // Consume newline

        if (userIdToApprove == 0) {
            System.out.println("Approval cancelled.");
            return;
        }

        String approveQry = "UPDATE tbl_user SET u_status = 'Approved' WHERE user_id = ?";
        db.updateRecord(approveQry, userIdToApprove);

        System.out.println("✅ User ID " + userIdToApprove + " has been APPROVED.");
    }

    private static void manageUsers() {
        int userChoice;
        do {
            System.out.println("\n===USER MENU===");
            System.out.println("1. Add user");
            System.out.println("2. View Users");
            System.out.println("3. Update User");
            System.out.println("4. Delete User");
            System.out.println("5. Back");
            System.out.print("Enter Choice: ");

            try {
                userChoice = sc.nextInt();
                sc.nextLine(); // Consume newline
            } catch (java.util.InputMismatchException e) {
                System.out.println("❌ Invalid input. Please enter a number.");
                sc.next(); // Consume invalid input
                sc.nextLine(); // Consume newline
                userChoice = 0; // Set to 0 to re-loop
            }


            switch (userChoice) {
                case 1:
                    addUser();
                    break;
                case 2:
                    viewUsers();
                    break;
                case 3:
                    updateUser();
                    break;
                case 4:
                    deleteUser();
                    break;
                case 5:
                    System.out.println("Returning to Application Menu.");
                    break;
                default:
                    if (userChoice != 0) {
                        System.out.println("❌ Invalid choice. Please try again.");
                    }
            }
        } while (userChoice != 6);
    }

    private static void addUser() {
        System.out.println("\n--- ADD USER ---");
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter password: "); // Added password field for completeness
        String pass = sc.nextLine();
        System.out.print("Enter user type (listener, artist, admin): ");
        String userType = sc.nextLine();
        
        String preferences = null;
        String genre = null;
        if (userType.equalsIgnoreCase("listener")) {
            System.out.print("Enter music preferences (e.g., 'Pop, Rock'): ");
            preferences = sc.nextLine();
        } else if (userType.equalsIgnoreCase("artist")) {
            System.out.print("Enter the genre of their music: ");
            genre = sc.nextLine();
        }

        String qry = "INSERT INTO tbl_user (name, email, u_pass, user_type, preferences, genre, u_status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        // Newly added users by an admin can be set directly to 'Approved'
        db.addRecord(qry, name, email, hashPassword(pass), userType, preferences, genre, "Pending"); 
System.out.println("✅ User added successfully! Status is now 'Pending' awaiting admin approval.");
        System.out.println("✅ User added successfully!");
    }

    private static void updateUser() {
        System.out.println("\n--- UPDATE USER ---");
        System.out.print("Enter user ID to update: ");
        int id;
        try {
            id = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for User ID. Please enter a number.");
            sc.nextLine();
            return;
        }
        
        System.out.print("Enter new name: ");
        String name = sc.nextLine();
        System.out.print("Enter new email: ");
        String email = sc.nextLine();
        System.out.print("Enter new user type (listener, artist, admin): ");
        String userType = sc.nextLine();

        String qry = "UPDATE tbl_user SET name = ?, email = ?, user_type = ? WHERE user_id = ?";
        db.updateRecord(qry, name, email, userType, id);
        System.out.println("✅ User updated successfully!");
    }

    private static void deleteUser() {
        System.out.println("\n--- DELETE USER ---");
        System.out.print("Enter user ID to delete: ");
        int id;
        try {
            id = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for User ID. Please enter a number.");
            sc.nextLine();
            return;
        }

        String qry = "DELETE FROM tbl_user WHERE user_id = ?";
        db.deleteRecord(qry, id);
        System.out.println("✅ User deleted successfully!");
    }

    // --- Song Management Methods (Existing) ---

    private static void manageSongs() {
        int songChoice;
        do {
            displaySongMenu();
            songChoice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (songChoice) {
                case 1:
                    addSong();
                    break;
                case 2:
                    viewSongs();
                    break;
                case 3:
                    updateSong();
                    break;
                case 4:
                    deleteSong();
                    break;
                case 5:
                    System.out.println("Returning to Application Menu.");
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        } while (songChoice != 5);
    }

    private static void displaySongMenu() {
        System.out.println("\n===SONG MENU===");
        System.out.println("1. Add Song");
        System.out.println("2. View Songs");
        System.out.println("3. Update Song");
        System.out.println("4. Delete Song");
        System.out.println("5. Back");
        System.out.print("Enter Choice: ");
    }
    
    // --- UPDATED: artistSongManagement now calls viewSongsByArtist() ---
    private static void artistSongManagement(String artistName) {
        int songChoice;
        do {
            // Updated to show the correct Artist name/Playlist
            System.out.println("\n===" + artistName.toUpperCase() + (artistName.equalsIgnoreCase("Winston Lee") ? "" : " PLAYLIST") + "===");
            System.out.println("1. Add new Songs");
            System.out.println("2. View My Song");
            System.out.println("3. Update Song");
            System.out.println("4. Delete Song");
            System.out.println("5. Exit");
            System.out.print("Enter Choice: ");

            try {
                songChoice = sc.nextInt();
                sc.nextLine(); // Consume newline
            } catch (java.util.InputMismatchException e) {
                System.out.println("❌ Invalid input. Please enter a number.");
                sc.next(); // Consume invalid input
                sc.nextLine(); // Consume newline
                songChoice = 0; // Set to 0 to re-loop
                continue;
            }

            switch (songChoice) {
                case 1:
                    // Using the new function that pre-fills the Artist name
                    addSongAsArtist(artistName);
                    break;
                case 2:
                    // *** KINI ANG GI-ILISAN: Nagtawag na sa function nga gi-filter ang kanta niining artist. ***
                    viewSongsByArtist(artistName); 
                    break;
                case 3:
                    updateSong();
                    break;
                case 4:
                    deleteSong();
                    break;
                case 5:
                    System.out.println("Returning to Artist Dashboard.");
                    break;
                default:
                    if (songChoice != 0) {
                        System.out.println("❌ Invalid choice. Please try again.");
                    }
            }
        } while (songChoice != 5);
    }

    // --- NEW FUNCTION: Simplified Add Song for the logged-in Artist ---
    private static void addSongAsArtist(String artistName) {
        System.out.println("\n--- ADD SONG FOR " + artistName.toUpperCase() + " ---");
        System.out.print("Enter song title: ");
        String title = sc.nextLine();
        // Artist name is automatically set
        String artist = artistName; 
        
        System.out.print("Enter album (optional, leave blank if none): ");
        String album = sc.nextLine();
        if (album.isEmpty()) {
            album = null; 
        }
        System.out.print("Enter genre ID for the song: ");
        int genreId;
        try {
            genreId = sc.nextInt();
            sc.nextLine(); 
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Genre ID. Please enter a number.");
            sc.nextLine(); 
            return;
        }

        String qry = "INSERT INTO tbl_song (title, artist, album, genre_id) VALUES (?, ?, ?, ?)";
        db.addRecord(qry, title, artist, album, genreId);
        System.out.println("✅ Song added successfully for " + artistName + "!");
    }

    // --- EXISTING FUNCTION: Generic Add Song (used by Admin/Others) ---
    private static void addSong() {
        System.out.println("\n--- ADD SONG ---");
        System.out.print("Enter song title: ");
        String title = sc.nextLine();
        System.out.print("Enter artist name: "); 
        String artist = sc.nextLine();
        System.out.print("Enter album (optional, leave blank if none): ");
        String album = sc.nextLine();
        if (album.isEmpty()) {
            album = null; 
        }
        System.out.print("Enter genre ID for the song: ");
        int genreId;
        try {
            genreId = sc.nextInt();
            sc.nextLine(); 
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Genre ID. Please enter a number.");
            sc.nextLine(); 
            return;
        }

        String qry = "INSERT INTO tbl_song (title, artist, album, genre_id) VALUES (?, ?, ?, ?)";
        db.addRecord(qry, title, artist, album, genreId);
        System.out.println("✅ Song added successfully!");
    }

    // --- NEW FUNCTION: View Songs Filtered by Artist Name ---
    private static void viewSongsByArtist(String artistName) {
        System.out.println("\n--- VIEW SONGS BY ARTIST: " + artistName.toUpperCase() + " ---");
        String songsQuery = "SELECT s.song_id, s.title, s.album, g.genre_name " +
                            "FROM tbl_song s LEFT JOIN tbl_genre g ON s.genre_id = g.genre_id " +
                            "WHERE s.artist = ?"; // **Filtering condition added here**
        String[] songsHeaders = {"ID", "Title", "Album", "Genre"};
        String[] songsColumns = {"song_id", "title", "album", "genre_name"};
        try {
            // Passing the artistName as a parameter to the query
            db.viewRecords(songsQuery, songsHeaders, songsColumns, artistName);
            System.out.println("✅ All songs displayed for " + artistName + ".");
        } catch (Exception e) {
            System.err.println("❌ Error viewing songs for " + artistName + ": " + e.getMessage());
        }
    }


    // --- EXISTING FUNCTION: View All Songs (Used by Admin/Listener) ---
    private static void viewSongs() {
        System.out.println("\n--- VIEW ALL SONGS ---");
        String songsQuery = "SELECT s.song_id, s.title, s.artist, s.album, g.genre_name " +
                            "FROM tbl_song s LEFT JOIN tbl_genre g ON s.genre_id = g.genre_id";
        String[] songsHeaders = {"ID", "Title", "Artist", "Album", "Genre"};
        String[] songsColumns = {"song_id", "title", "artist", "album", "genre_name"};
        try {
            db.viewRecords(songsQuery, songsHeaders, songsColumns);
            System.out.println("✅ All songs displayed.");
        } catch (Exception e) {
            System.err.println("❌ Error viewing songs: " + e.getMessage());
        }
    }

    private static void updateSong() {
        System.out.println("\n--- UPDATE SONG ---");
        System.out.print("Enter song ID to update: ");
        int id;
        try {
            id = sc.nextInt();
            sc.nextLine(); 
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Song ID. Please enter a number.");
            sc.nextLine(); 
            return;
        }
        
        System.out.print("Enter new title: ");
        String title = sc.nextLine();
        System.out.print("Enter new artist name: ");
        String artist = sc.nextLine();
        System.out.print("Enter new album (optional, leave blank if none): ");
        String album = sc.nextLine();
        if (album.isEmpty()) {
            album = null; 
        }
        System.out.print("Enter new genre ID: ");
        int genreId;
        try {
            genreId = sc.nextInt();
            sc.nextLine(); 
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Genre ID. Please enter a number.");
            sc.nextLine(); 
            return;
        }

        String qry = "UPDATE tbl_song SET title = ?, artist = ?, album = ?, genre_id = ? WHERE song_id = ?";
        db.updateRecord(qry, title, artist, album, genreId, id);
        System.out.println("✅ Song updated successfully!");
    }

    private static void deleteSong() {
        System.out.println("\n--- DELETE SONG ---");
        System.out.print("Enter song ID to delete: ");
        int id;
        try {
            id = sc.nextInt();
            sc.nextLine(); 
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Song ID. Please enter a number.");
            sc.nextLine(); 
            return;
        }
        
        String qry = "DELETE FROM tbl_song WHERE song_id = ?";
        db.deleteRecord(qry, id);
        System.out.println("✅ Song deleted successfully!");
    }

    // --- Genre Management Methods (Existing) ---

    private static void manageGenres() {
        int genreChoice;
        do {
            displayGenreMenu();
            genreChoice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (genreChoice) {
                case 1:
                    addGenre();
                    break;
                case 2:
                    viewGenres();
                    break;
                case 3:
                    updateGenre();
                    break;
                case 4:
                    deleteGenre();
                    break;
                case 5:
                    System.out.println("Returning to Application Menu.");
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        } while (genreChoice != 5);
    }

    private static void displayGenreMenu() {
        System.out.println("\n===GENRE MENU===");
        System.out.println("1. Add Genre");
        System.out.println("2. View Genres");
        System.out.println("3. Update Genre");
        System.out.println("4. Delete Genre");
        System.out.println("5. Back");
        System.out.print("Enter Choice: ");
    }

    private static void addGenre() {
        System.out.println("\n--- ADD GENRE ---");
        System.out.print("Enter new genre name: ");
        String genreName = sc.nextLine();

        String qry = "INSERT INTO tbl_genre (genre_name) VALUES (?)";
        db.addRecord(qry, genreName);
        System.out.println("✅ Genre added successfully!");
    }

    private static void viewGenres() {
        System.out.println("\n--- VIEW GENRES ---");
        String genresQuery = "SELECT genre_id, genre_name FROM tbl_genre";
        String[] genresHeaders = {"ID", "Genre Name"};
        String[] genresColumns = {"genre_id", "genre_name"};
        try {
            db.viewRecords(genresQuery, genresHeaders, genresColumns);
            System.out.println("✅ All genres displayed.");
        } catch (Exception e) {
            System.err.println("❌ Error viewing genres: " + e.getMessage());
        }
    }

    private static void updateGenre() {
        System.out.println("\n--- UPDATE GENRE ---");
        System.out.print("Enter genre ID to update: ");
        int id;
        try {
            id = sc.nextInt();
            sc.nextLine();
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Genre ID. Please enter a number.");
            sc.nextLine();
            return;
        }

        System.out.print("Enter new genre name: ");
        String genreName = sc.nextLine();

        String qry = "UPDATE tbl_genre SET genre_name = ? WHERE genre_id = ?";
        db.updateRecord(qry, genreName, id);
        System.out.println("✅ Genre updated successfully!");
    }

    private static void deleteGenre() {
        System.out.println("\n--- DELETE GENRE ---");
        System.out.print("Enter genre ID to delete: ");
        int id;
        try {
            id = sc.nextInt();
            sc.nextLine();
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Genre ID. Please enter a number.");
            sc.nextLine();
            return;
        }

        String qry = "DELETE FROM tbl_genre WHERE genre_id = ?";
        db.deleteRecord(qry, id);
        System.out.println("✅ Genre deleted successfully!");
    }

    // --- Rating Management Methods (Existing) ---

    private static void manageRatings() {
        int ratingChoice;
        do {
            displayRatingMenu();
            ratingChoice = sc.nextInt();
            sc.nextLine();

            switch (ratingChoice) {
                case 1:
                    addRating();
                    break;
                case 2:
                    viewRatings();
                    break;
                case 3:
                    updateRating();
                    break;
                case 4:
                    deleteRating();
                    break;
                case 5:
                    System.out.println("Returning to Application Menu.");
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        } while (ratingChoice != 5);
    }

    private static void displayRatingMenu() {
        System.out.println("\n===RATING MENU===");
        System.out.println("1. Add/Submit Rating");
        System.out.println("2. View All Ratings");
        System.out.println("3. Update Rating");
        System.out.println("4. Delete Rating");
        System.out.println("5. Back");
        System.out.print("Enter Choice: ");
    }

    private static void addRating() {
        System.out.println("\n--- ADD RATING ---");

        int userId, songId, ratingValue;

        try {
            System.out.print("Enter User ID submitting the rating: ");
            userId = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Song ID to rate: ");
            songId = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter rating (1-5): ");
            ratingValue = sc.nextInt();
            sc.nextLine();

            if (ratingValue < 1 || ratingValue > 5) {
                System.err.println("❌ Rating must be between 1 and 5.");
                return;
            }

        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input. Please enter a number for IDs and rating.");
            sc.nextLine();
            return;
        }


        // The tbl_rating table might have a unique constraint on (user_id, song_id)
        // For simplicity, we'll assume a new rating is added, but a real system might update the existing one.
        String qry = "INSERT INTO tbl_rating (user_id, song_id, rating) VALUES (?, ?, ?)";
        db.addRecord(qry, userId, songId, ratingValue);
        System.out.println("✅ Rating added/updated successfully!");
    }

    private static void viewRatings() {
        System.out.println("\n--- VIEW ALL RATINGS ---");

        String ratingsQuery = "SELECT r.rating_id, u.name AS user_name, s.title AS song_title, r.rating, r.rating_date " +
                              "FROM tbl_rating r " +
                              "JOIN tbl_user u ON r.user_id = u.user_id " +
                              "JOIN tbl_song s ON r.song_id = s.song_id"; // Assuming table name is 'tbl_song'
        String[] ratingsHeaders = {"ID", "User", "Song", "Rating", "Date"};
        String[] ratingsColumns = {"rating_id", "user_name", "song_title", "rating", "rating_date"};
        try {
            db.viewRecords(ratingsQuery, ratingsHeaders, ratingsColumns);
            System.out.println("✅ All ratings displayed.");
        } catch (Exception e) {
            System.err.println("❌ Error viewing ratings: " + e.getMessage());
        }
    }

    private static void updateRating() {
        System.out.println("\n--- UPDATE RATING ---");
        System.out.print("Enter rating ID to update: ");
        int id;
        int ratingValue;
        try {
            id = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Rating ID. Please enter a number.");
            sc.nextLine();
            return;
        }

        System.out.print("Enter new rating value (1-5): ");
        try {
            ratingValue = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Rating Value. Please enter a number.");
            sc.nextLine();
            return;
        }

        if (ratingValue < 1 || ratingValue > 5) {
            System.err.println("❌ Rating must be between 1 and 5.");
            return;
        }

        String qry = "UPDATE tbl_rating SET rating = ? WHERE rating_id = ?";
        db.updateRecord(qry, ratingValue, id);
        System.out.println("✅ Rating updated successfully!");
    }

    private static void deleteRating() {
        System.out.println("\n--- DELETE RATING ---");
        System.out.print("Enter rating ID to delete: ");
        int id;
        try {
            id = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Rating ID. Please enter a number.");
            sc.nextLine();
            return;
        }

        String qry = "DELETE FROM tbl_rating WHERE rating_id = ?";
        db.deleteRecord(qry, id);
        System.out.println("✅ Rating deleted successfully!");
    }


    // --- Playlist Management Methods (Existing) ---

    private static void managePlaylists() {
        int playlistChoice;
        do {
            displayPlaylistMenu();
            playlistChoice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (playlistChoice) {
                case 1:
                    addPlaylist();
                    break;
                case 2:
                    viewPlaylists();
                    break;
                case 3:
                    addSongToPlaylist();
                    break;
                case 4:
                    viewPlaylistSongs();
                    break;
                case 5:
                    deletePlaylist();
                    break;
                case 6:
                    System.out.println("Returning to Application Menu.");
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        } while (playlistChoice != 6);
    }

    private static void displayPlaylistMenu() {
        System.out.println("\n===PLAYLIST MENU===");
        System.out.println("1. Create Playlist");
        System.out.println("2. View All Playlists");
        System.out.println("3. Add Song to Playlist");
        System.out.println("4. View Songs in a Playlist");
        System.out.println("5. Delete Playlist");
        System.out.println("6. Back");
        System.out.print("Enter Choice: ");
    }

    private static void addPlaylist() {
        System.out.println("\n--- CREATE PLAYLIST ---");
        System.out.print("Enter playlist name: ");
        String playlistName = sc.nextLine();
        System.out.print("Enter the User ID for the playlist owner: ");
        int userId;
        try {
            userId = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for User ID. Please enter a number.");
            sc.nextLine();
            return;
        }

        // Assuming a table named 'tbl_playlist' with columns: playlist_id, playlist_name, user_id
        String qry = "INSERT INTO tbl_playlist (playlist_name, user_id) VALUES (?, ?)";
        db.addRecord(qry, playlistName, userId);
        System.out.println("✅ Playlist '" + playlistName + "' created successfully!");
    }

  private static void viewPlaylists() {
    System.out.println("\n--- VIEW ALL PLAYLISTS ---");
    // Joining with tbl_user to show the owner's name
    String playlistsQuery = "SELECT p.playlist_id, p.playlist_name, u.name AS owner_name " +
                            "FROM tbl_playlist p JOIN tbl_user u ON p.user_id = u.user_id";
    String[] playlistsHeaders = {"ID", "Name", "Owner"};
    String[] playlistsColumns = {"playlist_id", "playlist_name", "owner_name"};
    try {
        db.viewRecords(playlistsQuery, playlistsHeaders, playlistsColumns); // *Kini ang unang display*
        System.out.println("✅ All playlists displayed.");
    } catch (Exception e) {
        System.err.println("❌ Error viewing playlists: " + e.getMessage());
    }
    List<Map<String, Object>> playlistList = db.fetchRecords(playlistsQuery); // *Kini ang ikaduhang fetch*

    if (playlistList == null || playlistList.isEmpty()) { // *Kini ang naghatag sa imong error*
        System.out.println("\n--- 🚫 No playlists found in the system. ---");
        return;
    }

    // Display all playlists in a readable format
    System.out.println("=========================================================");
    System.out.println("===               ALL PLAYLISTS               ===");
    System.out.printf("| %-5s | %-30s | %-15s |\n", "ID", "PLAYLIST NAME", "OWNER");
    System.out.println("=========================================================");
    
    for (Map<String, Object> playlist : playlistList) {
        System.out.printf("| %-5s | %-30s | %-15s |\n", 
            playlist.get("playlist_id"), 
            playlist.get("playlist_name"), 
            playlist.get("owner_name")
        );
    }
    System.out.println("=========================================================");
    System.out.println("✅ All playlists displayed.");
}
    

    private static void addSongToPlaylist() {
        System.out.println("\n--- ADD SONG TO PLAYLIST ---");
        int playlistId, songId;

        try {
            System.out.print("Enter Playlist ID to add song to: ");
            playlistId = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Song ID to add: ");
            songId = sc.nextInt();
            sc.nextLine();

        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input. Please enter a number for IDs.");
            sc.nextLine();
            return;
        }

        // Assuming a junction table 'tbl_playlist_songs' with columns: playlist_id, song_id
        String qry = "INSERT INTO tbl_playlist_songs (playlist_id, song_id) VALUES (?, ?)";
        db.addRecord(qry, playlistId, songId);
        System.out.println("✅ Song ID " + songId + " added to Playlist ID " + playlistId + " successfully!");
    }

    private static void viewPlaylistSongs() {
        System.out.println("\n--- VIEW SONGS IN A PLAYLIST ---");
        System.out.print("Enter Playlist ID to view songs: ");
        int playlistId;
        try {
            playlistId = sc.nextInt();
            sc.nextLine();
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input. Please enter a number for the ID.");
            sc.nextLine();
            return;
        }

        String songsQuery = "SELECT s.song_id, s.title, s.artist " +
                            "FROM tbl_playlist_songs ps JOIN tbl_song s ON ps.song_id = s.song_id " +
                            "WHERE ps.playlist_id = ?";
        String[] songsHeaders = {"ID", "Title", "Artist"};
        String[] songsColumns = {"song_id", "title", "artist"};
        try {
            db.viewRecords(songsQuery, songsHeaders, songsColumns, playlistId);
            System.out.println("✅ Songs in Playlist ID " + playlistId + " displayed.");
        } catch (Exception e) {
            System.err.println("❌ Error viewing playlist songs: " + e.getMessage());
        }
    }

    private static void deletePlaylist() {
        System.out.println("\n--- DELETE PLAYLIST ---");
        System.out.print("Enter playlist ID to delete: ");
        int id;
        try {
            id = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (java.util.InputMismatchException e) {
            System.err.println("❌ Invalid input for Playlist ID. Please enter a number.");
            sc.nextLine();
            return;
        }

        // NOTE: A real system should delete records from tbl_playlist_songs first due to foreign key constraints.
        // DELETE from junction table
        String deleteSongsQry = "DELETE FROM tbl_playlist_songs WHERE playlist_id = ?";
        db.deleteRecord(deleteSongsQry, id);
        
        // DELETE from main playlist table
        String deletePlaylistQry = "DELETE FROM tbl_playlist WHERE playlist_id = ?";
        db.deleteRecord(deletePlaylistQry, id);
        System.out.println("✅ Playlist ID " + id + " and all its songs deleted successfully!");
    }
    
    // --- Application Menu (AFTER SUCCESSFUL LOGIN) ---
    private static void adminBoard(config db, Scanner sc) {
        int mainChoice;

        do {
            displayAppMenu();
             try {
                mainChoice = sc.nextInt();
                sc.nextLine(); // Consume newline
            } catch (java.util.InputMismatchException e) {
                System.out.println("❌ Invalid input. Please enter a number.");
                sc.next(); // Consume invalid input
                sc.nextLine(); // Consume newline
                mainChoice = 0; // Set to 0 to re-loop
            }


            switch (mainChoice) {
                case 1:
                    manageUsers();
                    break;
                case 2:
                    manageSongs();
                    break;
                case 3:
                    manageGenres(); 
                    break;
                case 4:
                    manageRatings(); 
                    break;
                case 5:
                    managePlaylists();
                    break;
                case 6:
                    System.out.println("Logging out... Returning to Main Menu.");
                    break;
                default:
                    if (mainChoice != 0) {
                        System.out.println("Invalid choice. Please try again.");
                    }
            }
        } while (mainChoice != 6);
    }

    // --- UPDATED ARTIST DASHBOARD ---
    private static void artistDashboard(config db, Map<String, Object> user, Scanner sc) {
        int artistChoice;
        do {
            System.out.println("\n=============================");
            System.out.println("===    ARTIST DASHBOARD     ===");
            System.out.println("=============================");
            // The five artists requested:
            System.out.println("1. Shawn Mendes");
            System.out.println("2. Bruno Major ");
            System.out.println("3. Winston Lee ");
            System.out.println("4. Range999 ");
            System.out.println("5. Ed Sheeran ");
            System.out.println("6. Logout"); // Exit option
            System.out.print("Enter Choice: ");

            try {
                artistChoice = sc.nextInt();
                sc.nextLine(); // Consume newline
            } catch (java.util.InputMismatchException e) {
                System.out.println("❌ Invalid input. Try Again.");
                sc.next(); // Consume invalid input
                sc.nextLine(); // Consume newline
                artistChoice = 0; // Set to 0 to re-loop
                continue;
            }

            switch (artistChoice) {
                case 1:
                    artistSongManagement("Shawn Mendes");
                    break;
                case 2:
                    artistSongManagement("Bruno Major");
                    break;
                case 3:
                    artistSongManagement("Winston Lee");
                    break;
                case 4:
                    artistSongManagement("Range999");
                    break;
                case 5:
                    artistSongManagement("Ed Sheeran");
                    break;
                case 6:
                    System.out.println("Logging out... . 👋");
                    break;
                default:
                    if (artistChoice != 0) {
                        System.out.println("❌ Invalid choice. Try Again.");
                    }
            }
        } while (artistChoice != 6);
    }
    
    private static void listenerBoard(config db, Scanner sc) {
    int listenerChoice;
    do {
        System.out.println("\n===========================");
        System.out.println("=== LISTENER DASHBOARD ===");
        System.out.println("===========================");
        System.out.println("1. View All Songs");
        System.out.println("2. Manage My Playlists"); // Will call managePlaylists()
        System.out.println("3. Rate a Song");        // Will call addRating()
        System.out.println("4. Logout");
        System.out.print("Enter your choice: ");

        try {
            listenerChoice = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (java.util.InputMismatchException e) {
            System.out.println("❌ Invalid input. Please enter a number.");
            sc.next(); // Consume invalid input
            sc.nextLine(); // Consume newline
            listenerChoice = 0; // Set to 0 to re-loop
            continue;
        }

        switch (listenerChoice) {
            case 1:
                // Reusing the existing viewSongs() which shows song, artist, album, and genre.
                viewSongs();
                break;
            case 2:
                // Listener can manage their playlists (create, view, add songs, delete)
                // Note: The existing managePlaylists() is generic; a production system should 
                // modify it to only show/allow changes to *their* playlists using the user ID.
                managePlaylists();
                break;
            case 3:
                // Listener can rate a song. This calls the existing addRating().
                // Note: It asks for User ID, which is redundant after login. 
                // A better version would pass the current user's ID to addRating.
                addRating();
                break;
            case 4:
                System.out.println("Logging out... Goodbye! 👋");
                // The loop breaks, and execution returns to the main menu.
                break;
            default:
                if (listenerChoice != 0) {
                    System.out.println("❌ Invalid choice. Please try again.");
                }
        }
    } while (listenerChoice != 4);
}
    
    private static void displayAppMenu() {
        int adminChoice;
        do {
        System.out.println("\n=============================");
        System.out.println("===    ADMIN DASHBOARD    ===");
        System.out.println("=============================");
        System.out.println("1. Approve Pending User Accounts");
        System.out.println("2. Log Out "); // Gi-usab na og "Back"
        System.out.print("Enter Choice: ");

        try {
            adminChoice = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (java.util.InputMismatchException e) {
            System.out.println("");
            sc.next(); // Consume invalid input
            sc.nextLine(); // Consume newline
            adminChoice = 0; // Set to 0 to re-loop
        }

        switch (adminChoice) {
            case 1:
                // I-assume nga naa kay function nga managePendingUsers() nga magpakita sa listahan
                managePendingUsers();
                break;
            case 2:
                // Pag-exit sa loop, mobalik sa main() nga nagpakita sa Main Menu (Login/Register)
                System.out.println("Log out. 👋");
                break;
            default:
                if (adminChoice != 0) {
                    System.out.println("❌ Invalid choice. Try Again.");
                }
        }
    } while (adminChoice != 2);
}

    
    public static void main(String[] args) {
    
    
    config.connectDB();
    
    
    int choice;
    do {
        System.out.println("-------------------------");
        System.out.println("      MAIN MENU        ");
        System.out.println("-------------------------");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.println("-------------------------");
        System.out.print("Enter choice: ");

        try {
            
            choice = sc.nextInt();
            sc.nextLine(); 
        } catch (java.util.InputMismatchException e) {
            System.out.println("❌ Invalid input. Please enter a number.");
            sc.next();
            sc.nextLine();
            choice = 0; 
        }


        switch (choice) {
            case 1:
                
                System.out.print("Enter Email: ");
                String loginEmail = sc.nextLine().trim();
                System.out.print("Enter Password: ");
                String loginPass = sc.nextLine().trim();
    String hashedLoginPass = hashPassword(loginPass);

String sqlLogin = "SELECT user_id, name, email, user_type, u_status FROM tbl_user WHERE email = ? AND u_pass = ?";
List<Map<String, Object>> userList = db.fetchRecords(sqlLogin, loginEmail, hashedLoginPass);

    
                if (userList == null || userList.isEmpty()) {
                    System.out.println("Invalid credentials!");
                } else {
                    Map<String, Object> user = userList.get(0);
                    String status = user.get("u_status").toString().trim();
                    String type = user.get("user_type").toString().trim();
                    String name = user.get("name").toString().trim();
    
                    if (status.equalsIgnoreCase("Pending")) {
                        System.out.println("Account pending approval. Please wait for admin approval.");
                    } else if (status.equalsIgnoreCase("Approved")) {
                        System.out.println("Account already approved. Welcome, " + name + "!");
                        
                        
                        switch (type.toLowerCase()) {
                            case "admin":
                                adminBoard(db, sc); 
                                break;
                            case "artist":
                                artistDashboard(db, user, sc); 
                                break;
                            case "listener":
                                listenerBoard(db, sc); 
                                break;
                            default:
                                System.out.println("Unknown user type: " + type);
                        }
                    } else {
                        System.out.println("Account status unknown: " + status);
                    }
                }
                break;
            case 2:
                
                System.out.println("\n--- USER REGISTRATION ---");
                System.out.print("Enter Full Name: ");
                String regName = sc.nextLine();
                System.out.print("Enter Email: ");
                String regEmail = sc.nextLine();
                System.out.print("Enter Password: ");
                String regPass = sc.nextLine();
                
                
                String regType = null;
                while (regType == null) {
                    System.out.println("\nSelect User Type:");
                    System.out.println("1. Admin");
                    System.out.println("2. Artist");
                    System.out.println("3. Listener");
                    System.out.print("Enter type choice (1, 2, or 3): ");
                    
                    if (!sc.hasNextInt()) {
                        System.out.println("❌ Invalid input. Please enter a number.");
                        sc.next(); 
                        sc.nextLine(); 
                        continue;
                    }

                    int typeChoice = sc.nextInt();
                    sc.nextLine(); 

                    switch (typeChoice) {
                        case 1: regType = "Admin"; break;
                        case 2: regType = "Artist"; break;
                        case 3: regType = "Listener"; break;
                        default: System.out.println("❌ Invalid type selection! Please try again.");
                    }
                }
                
                String checkSql = "SELECT email FROM tbl_user WHERE email = ?";
                List<Map<String, Object>> existingUser = db.fetchRecords(checkSql, regEmail);

                if (existingUser != null && !existingUser.isEmpty()) {
                    System.out.println("🚫 **Registration Failed:** An account with the email '" + regEmail + "' already exists!");
                    break;
                }

                String status = "Pending";
                
                String hashedRegPass = hashPassword(regPass); 
                String insertUser = "INSERT INTO tbl_user (name, email, u_pass, user_type, u_status) VALUES (?, ?, ?, ?, ?)";
                db.addRecord(insertUser, regName, regEmail, hashedRegPass, regType, status);
                System.out.println("✅ Registration successful as " + regType + "! Awaiting admin approval.");
                
                break;
            case 3:
                System.out.println("Exiting program. Goodbye! 👋");
                sc.close();
                System.exit(0); 
                break;
            default:
                if (choice != 0) {
                    System.out.println("Invalid choice!");
                }
                break;
        }
    } while (choice != 4);
    
    
    sc.close();
}
}