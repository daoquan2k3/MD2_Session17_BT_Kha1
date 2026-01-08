package ss17;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ss17_kha1 {
    public static class Movie {
        private int id;
        private String title;
        private String director;
        private int year;
        public int AUTO_ID = 1;

        public Movie() {
            this.id = AUTO_ID++;
        }

        public Movie(String title, String director, int year) {
            this.id = AUTO_ID++;
            this.title = title;
            this.director = director;
            this.year = year;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDirector() {
            return director;
        }

        public void setDirector(String director) {
            this.director = director;
        }

        public int getYear() {
            return year;
        }

        public void setYear(int year) {
            this.year = year;
        }

        @Override
        public String toString() {
            return String.format("Mã phim: %d - Tên phim: %s - Đạo diễn: %s - NXB: %d",
                    id, title, director, year);
        }
    }

    public static class ConnectionDB {
        private static final String url = "jdbc:postgresql://localhost:5432/ss17_kha1";
        private static final String username = "postgres";
        private static final String password = "kimquan1";

        public static Connection openConnection() {
            Connection conn = null;
            try {
                conn = DriverManager.getConnection(url, username, password);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return conn;
        }

        public static void closeConnection(Connection conn, CallableStatement callSt) {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            if (callSt != null) {
                try {
                    callSt.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    public static class MovieBusiness {
        public static List<Movie> findAll() {
            Connection conn = null;
            CallableStatement callSt = null;
            List<Movie> movieList = null;
            try {
                conn = ConnectionDB.openConnection();
                callSt = conn.prepareCall("call list_movies()");
                boolean result = callSt.execute();
                if (result) {
                    movieList = new ArrayList<Movie>();
                    ResultSet rs = callSt.getResultSet();
                    while (rs.next()) {
                        Movie movie = new Movie();
                        movie.setId(rs.getInt("id"));
                        movie.setTitle(rs.getString("title"));
                        movie.setDirector(rs.getString("director"));
                        movie.setYear(rs.getInt("year"));
                        movieList.add(movie);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                ConnectionDB.closeConnection(conn, callSt);
            }
            return movieList;
        }

        public static Movie findById(int id) {
            Connection conn = null;
            CallableStatement callSt = null;
            Movie movie = null;
            try {
                conn = ConnectionDB.openConnection();
                callSt = conn.prepareCall("select * from find_movie_by_id(?)");
                callSt.setInt(1, id);
                boolean result = callSt.execute();
                if (result) {
                    ResultSet rs = callSt.getResultSet();
                    while (rs.next()) {
                        movie = new Movie();
                        movie.setId(rs.getInt("id"));
                        movie.setTitle(rs.getString("title"));
                        movie.setDirector(rs.getString("director"));
                        movie.setYear(rs.getInt("year"));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                ConnectionDB.closeConnection(conn, callSt);
            }
            return movie;
        }

        public static boolean createMovie(Movie movie) {
            Connection conn = null;
            CallableStatement callSt = null;
            try {
                conn = ConnectionDB.openConnection();
                callSt = conn.prepareCall("call add_movie(?,?,?)");
                callSt.setString(1, movie.getTitle());
                callSt.setString(2, movie.getDirector());
                callSt.setInt(3, movie.getYear());
                callSt.execute();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                ConnectionDB.closeConnection(conn, callSt);
            }
            return false;
        }

        public static boolean updateMovie(Movie movie) {
            Connection conn = null;
            CallableStatement callSt = null;
            try {
                conn = ConnectionDB.openConnection();
                callSt = conn.prepareCall("call update_movie(?,?,?,?)");
                callSt.setInt(1, movie.getId());
                callSt.setString(2, movie.getTitle());
                callSt.setString(3, movie.getDirector());
                callSt.setInt(4, movie.getYear());
                callSt.execute();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                ConnectionDB.closeConnection(conn, callSt);
            }
            return false;
        }

        public static boolean deleteMovie(Movie movie) {
            Connection conn = null;
            CallableStatement callSt = null;
            try {
                conn = ConnectionDB.openConnection();
                callSt = conn.prepareCall("call delete_movie(?)");
                callSt.setInt(1, movie.getId());
                callSt.execute();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                ConnectionDB.closeConnection(conn, callSt);
            }
            return false;
        }
    }

    public static class MovieManagement {
        static void addMovie(String title, String director, int year) {
            Movie movie = new Movie(title, director, year);
            boolean result = MovieBusiness.createMovie(movie);

            if (result) {
                System.out.println("Thêm phim thành công");
            } else {
                System.err.println("Thêm phim thất bại");
            }
        }

        static void listMovies() {
            List<Movie> movieList = MovieBusiness.findAll();
            if (movieList.isEmpty()) {
                System.out.println("Danh sách phim trống");
            } else {
                System.out.println("Danh sách phim");
                movieList.forEach(System.out::println);
            }
        }

        static void updateMovie(int id, String title, String director, int year) {
            Movie movieCheck = MovieBusiness.findById(id);
            if (movieCheck != null) {
                Movie movieUpdate = new Movie(title, director, year);
                if (MovieBusiness.updateMovie(movieUpdate)) {
                    System.out.println("Cập nhật thành công!");
                } else {
                    System.out.println("Cập nhật thất bại");
                }
            } else {
                System.out.println("Không tìm thấy phim có mã: " + id);
            }
        }

        static void deleteMovie(int id) {
            Movie movieCheck = MovieBusiness.findById(id);
            if (movieCheck != null) {
                boolean result = MovieBusiness.deleteMovie(movieCheck);
                if (result) {
                    System.out.println("Xóa phim thành công");
                } else {
                    System.out.println("Xóa thất bại");
                }
            } else {
                System.out.println("Không tìm thấy phim để xóa");
            }
        }
    }

    static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("=================MOVIE MANAGE===================");
            System.out.println("1. Danh sách phim");
            System.out.println("2. Thêm phim");
            System.out.println("3. Sửa phim");
            System.out.println("4. Xóa phim");
            System.out.println("5. Thoát");
            System.out.println("Lựa chọn của bạn");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1:
                    MovieManagement.listMovies();
                    break;
                case 2:
                    System.out.println("Nhập tên phim: ");
                    String title = sc.nextLine();
                    System.out.println("Nhập tên đạo diễn");
                    String director = sc.nextLine();
                    System.out.println("Nhập năm sản xuất: ");
                    int year = Integer.parseInt(sc.nextLine());
                    MovieManagement.addMovie(title, director, year);
                    break;
                case 3:
                    System.out.println("Nhập mã phim cần sửa: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.println("Nhập tên phim mới: ");
                    String newTitle = sc.nextLine();
                    System.out.println("Nhập tên đạo diễn mới: ");
                    String newDirector = sc.nextLine();
                    System.out.println("Nhập năm sản xuất mới: ");
                    int newYear = Integer.parseInt(sc.nextLine());
                    MovieManagement.updateMovie(id, newTitle, newDirector, newYear);
                    break;
                case 4:
                    System.out.println("Nhập vào mã phim cần xóa: ");
                    int newId = Integer.parseInt(sc.nextLine());
                    MovieManagement.deleteMovie(newId);
                    break;
                case 5:
                    System.exit(0);
                default:
                    System.out.println("Vui lòng chọn từ 1-5");
            }
        }
    }
}
