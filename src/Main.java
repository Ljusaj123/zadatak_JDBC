import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        DataSource dataSource = createDataSource();

        try (Connection connection = dataSource.getConnection()) {

            System.out.println("Uspješno ste spojeni na bazu!");

            while (true) {
                ispisIzbornika();

                int odabir = sc.nextInt();
                sc.nextLine();

                if (odabir == 5) {
                    System.out.println("Kraj programa.");
                    break;
                }

                obradiOdabir(odabir, sc, connection);
            }

        } catch (SQLException e) {
            System.err.println("Greška prilikom spajanja na bazu podataka!");
            e.printStackTrace();
        } finally {
            sc.close();
        }
    }

    private static void obradiOdabir(int odabir, Scanner sc, Connection connection) {
        switch (odabir) {
            case 1:
                unosDrzave(connection, sc);
                break;
            case 2:
                izmjenaDrzave(connection, sc);
                break;
            case 3:
                brisanjeDrzave(connection, sc);
                break;
            case 4:
                prikazDrzava(connection);
                break;
            default:
                System.out.println("Neispravan odabir.");
        }
    }

    private static void prikazDrzava(Connection connection) {
        String sql = "SELECT IDDrzava, Naziv FROM Drzava ORDER BY Naziv";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("IDDrzava") + " " +
                                rs.getString("Naziv")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void brisanjeDrzave(Connection connection, Scanner sc) {
        System.out.println("Unesite ID države koju želite obrisati");
        int idDrzave = sc.nextInt();
        sc.nextLine();

//        Nije siguran način - SQL injection
//        String sql ="DELETE FROM Drzava WHERE IDDrzava = " + idDrzave
        String sql = "DELETE FROM Drzava WHERE IDDrzava = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idDrzave);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Država je uspješno obrisana.");
            } else {
                System.out.println("Ne postoji država s tim ID-om.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void izmjenaDrzave(Connection connection, Scanner sc) {
        System.out.print("Unesite ID države koju želite izmijeniti: ");
        int idDrzave = sc.nextInt();
        sc.nextLine();

        System.out.print("Unesite novi naziv države: ");
        String noviNaziv = sc.nextLine();

        if (noviNaziv.isBlank()) {
            System.out.println("Naziv ne smije biti prazan.");
            return;
        }

        String sql = "UPDATE Drzava SET Naziv = ? WHERE IDDrzava = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, noviNaziv);
            ps.setInt(2, idDrzave);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Država je uspješno izmijenjena.");
            } else {
                System.out.println("Ne postoji država s tim ID-om.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void unosDrzave(Connection connection, Scanner sc) {
        System.out.print("Unesite naziv nove države: ");
        String naziv = sc.nextLine();

        if (naziv.isBlank()) {
            System.out.println("Naziv ne smije biti prazan.");
            return;
        }

        String sql = "INSERT INTO Drzava (Naziv) VALUES (?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, naziv);

            int rowsAffected = ps.executeUpdate();

            System.out.println("Dodano redaka: " + rowsAffected);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //Metoda za stvaranje DataSource objekta
    private static DataSource createDataSource() {
        SQLServerDataSource ds = new SQLServerDataSource();
        ds.setServerName("localhost\\SQLEXPRESS");
        ds.setDatabaseName("AdventureWorksOBP");
        ds.setUser("sa");
        ds.setPassword("SQL");
        ds.setEncrypt(false);

        return ds;
    }

    private static void ispisIzbornika() {
        System.out.println("Odaberite iz izbornika:");
        System.out.println("1 - Unos nove države");
        System.out.println("2 - Izmjena postojeće države");
        System.out.println("3 - Brisanje potojeće države");
        System.out.println("4 - Prikaz svih država sortiranih po nazivu");
        System.out.println("5 - Izlaz");
    }
}