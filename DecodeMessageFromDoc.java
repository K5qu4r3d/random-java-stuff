import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class has a function that takes a Google Doc URL containing a table of x-coordinates, characters and y-coordinates
 * and outputs a grid represents the decoded message from said table.
 */

public class DecodeMessageFromDoc {
    public static void decodeMessage(String url) {
        String tableHtml = getTableHTMLFromURL(url);

        if (!tableHtml.isEmpty()) {
            // use RegEx to look at each "<span>" element
            Pattern p = Pattern.compile("<span");
            Matcher m = p.matcher(tableHtml);

            // list to hold coordinates
            List<String> coordinates = new ArrayList<>();

            // list to hold characters corresponding to each coordinate
            StringBuilder coordSB = new StringBuilder();
            List<Character> characters = new ArrayList<>();

            // value to determine whether the value is x-coord (0), character (1) or y-coord (2)
            int index = 0;

            while (m.find()) {
                // get next "<span>" string
                String tableHtmlSubstr = tableHtml.substring(m.start());

                // skip over headers
                if (tableHtmlSubstr.indexOf("coordinate") > 0
                        || tableHtmlSubstr.indexOf("character".toLowerCase()) > 0) {
                    continue;
                }

                // get index of closing "</span>" tag
                int nextSpanEndTagIdx = tableHtmlSubstr.indexOf("</span>");

                // get string of "<span>" without "</span>"
                String span = tableHtmlSubstr.substring(0, nextSpanEndTagIdx);

                // split span string, get value just before "</span>"
                String value = span.split(">")[1];

                switch (index) {
                    case 0: // value is x-coordinate
                        // add x value to coordinate string
                        coordSB.append(value).append(',');

                        break;
                    case 1: // value is a character
                        // add character to list
                        characters.add(value.charAt(0));
                        break;
                    case 2: // value is y-coordinate
                        // add y value to coordinate string
                        coordSB.append(value);

                        // add coordinate to coordinates list
                        coordinates.add(coordSB.toString());

                        // reset the StringBuilder
                        coordSB = new StringBuilder();

                        break;
                }

                // update type-of-value index
                if (index < 2) {
                    index++;
                } else {
                    index = 0;
                }
            }

            printCharacters(coordinates, characters);
        }
    }

    private static String getTableHTMLFromURL(String url) {
        String tableHTML = "";

        try {
            // get the raw HTML data from the Google doc
            URI uri = new URI(url);
            URLConnection conn = uri.toURL().openConnection();
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));

            // find the table HTML code
            String inputLine;
            while ((inputLine = br.readLine()) != null) {
                if (inputLine.contains("<table")) {
                    int beginTableTagIndex = inputLine.indexOf("<table");
                    int endTableTagIndex = inputLine.indexOf("</table>") + 8;

                    tableHTML = inputLine.substring(beginTableTagIndex, endTableTagIndex);
                }
            }
            br.close();
        } catch (URISyntaxException | IOException e) {
            throw new RuntimeException(e);
        }

        return tableHTML;
    }

    private static void printCharacters(/*int xMax, int yMax, */List<String> coordinates, List<Character> characters) {
        // find max x and y values for grid
        int xMax = 0;
        int yMax = 0;
        for (String coordinate : coordinates) {
            int x = Integer.parseInt(coordinate.split(",")[0]);
            int y = Integer.parseInt(coordinate.split(",")[1]);

            if (x > xMax) {
                xMax = x;
            }

            if (y > yMax) {
                yMax = y;
            }
        }

        // create grid
        char[][] outputGrid = new char[yMax + 1][xMax + 1];

        // fill grid with spaces
        for (int y = 0; y <= yMax; y++) {
            for (int x = 0; x <= xMax; x++) {
                outputGrid[y][x] = ' ';
            }
        }

        // set characters to designated spots
        for (int i = 0; i < characters.size(); i++) {
            int xPos = Integer.parseInt(coordinates.get(i).split(",")[0]);
            int yPos = Integer.parseInt(coordinates.get(i).split(",")[1]);
            outputGrid[yPos][xPos] = characters.get(i);
        }

        // print characters starting from y in reverse count
        // account for Java outputting from top to bottom
        for (int y = yMax; y >= 0; y--) {
            for (int x = 0; x <= xMax; x++) {
                System.out.print(outputGrid[y][x]);
            }
            System.out.println();
        }
    }
}
