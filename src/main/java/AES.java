import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class AES {

    public static void main(String[] args) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(
                "node", "encrypt.js", "encrypt", "hello", "1"
        );

        pb.redirectErrorStream(true);
        Process p = pb.start();

        BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
        var lines = reader.readLine();
        var line = "";
        while ((line = reader.readLine()) != null) {
            lines += line + "\n";
        }

        var dec = lines.split("\n")[lines.split("\n").length - 1];
        System.out.println(dec);


        ProcessBuilder pb2 = new ProcessBuilder(
                "node", "encrypt.js", "decrypt", dec, "1"
        );
        pb2.redirectErrorStream(true);
        Process p2 = pb2.start();

        reader = new BufferedReader(new InputStreamReader(p2.getInputStream()));
        var lines2 = reader.readLine();
        var line2 = "";
        while ((line2 = reader.readLine()) != null) {
            lines2 += line2 + "\n";
        }

        System.out.println(lines2);
    }
}
