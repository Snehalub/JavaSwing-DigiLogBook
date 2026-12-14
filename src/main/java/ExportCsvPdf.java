import java.io.*;
import java.util.*;
import java.util.List;

import javax.swing.*;
import java.awt.*;

// PDF Export 
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class ExportCsvPdf {
    private static File fileToSave;
    private static JFileChooser fileChooser;
    private ArrayList<SessionGroup> selectedGroups;

    ExportCsvPdf(String type, ArrayList<SessionGroup> selectedGroups) {

        if (selectedGroups.size() < 1) {
            JOptionPane.showMessageDialog(null, "Nothing to export.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        this.selectedGroups = selectedGroups;

        fileChooser = new JFileChooser();
        if (type.equals("CSV")) {
            fileChooser.setDialogTitle("Save as CSV");
        } else if (type.equals("PDF")) {
            fileChooser.setDialogTitle("Save as PDF");
        }

        int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection != JFileChooser.APPROVE_OPTION) {
            return; // User cancelled the operation.
        }

        fileToSave = fileChooser.getSelectedFile();

        if (type.equals("CSV"))
            exportGroupedDataToCSV();
        else if (type.equals("PDF"))
            exportGroupedDataToPdf();

    }

    // This method will generate a CSV from a List<SessionGroup>.
    public void exportGroupedDataToCSV() {
        if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
            fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(fileToSave))) {
            // Define headers. 
            pw.print("Login Time,USN,Name,");
            for (String category : DataPlace.configMap.keySet()) {
                pw.print(category + ",");
            }
            pw.println("Logout Time,Session ID");

            for (SessionGroup group : selectedGroups) {
                // Add a line to separate groups
                // pw.println("------------------------- Group:  -------------------------");

                // Write the records for the current group

                for (SessionRecord record : group.records) {
                    pw.print(escapeCSV(record.getLoginTime().toString()) + ",");
                    pw.print(escapeCSV(record.getUsn()) + ",");
                    pw.print(escapeCSV(record.getName()) + ",");

                    // Dynamic Categories (Subject, Department, etc.)
                    for (String category : DataPlace.configMap.keySet()) {
                        // Get value from map, use empty string if not found to keep CSV columns aligned
                        String val = record.attributes.getOrDefault(category, "");
                        pw.print(escapeCSV(val) + ",");
                    }

                    if (record.getLogoutTime() != null) pw.print(escapeCSV(record.getLogoutTime().toString()) + ",");
                    else pw.print("Ongoing");

                    pw.print(escapeCSV(record.getSessionId()));
                    pw.println();

                }
            }

            JOptionPane.showMessageDialog(null, "Exported to: " + fileToSave.getAbsolutePath(), "Success",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error exporting file: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        
        // If the value contains a comma, a newline, or a double quote
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            // Double quotes inside a value must be escaped by doubling them (" becomes "")
            String escapedValue = value.replace("\"", "\"\"");
            return "\"" + escapedValue + "\"";
        }
        return value;
    }

    // This method generate a PDF from a List<SessionGroup>.
    public void exportGroupedDataToPdf() {

        if (!fileToSave.getName().toLowerCase().endsWith(".pdf")) {
            fileToSave = new File(fileToSave.getAbsolutePath() + ".pdf");
        }

        try (PDDocument document = new PDDocument()) {

            // Define fonts and colors needed for the heading and body
            final PDType1Font BOLD_FONT = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            final int HEADING_FONT_SIZE = 14;
            final int HEADING_SPACE = 20;

            for (SessionGroup group : selectedGroups) {
                // Create a new page for the new group
                PDPage page = new PDPage(PDRectangle.LEGAL);
                document.addPage(page);
                PDPageContentStream contentStream = new PDPageContentStream(document, page);

                int yPosition = 970; // Increased to give more room at the top
                int margin = 50;
                int pageWidth = (int) page.getMediaBox().getWidth();

                // --- Draw Group Heading --

                // Define constants for the heading box (adjust these values as needed)
                final int BOX_HEIGHT = 55;
                final int BOX_WIDTH = pageWidth - 2 * margin;
                final int ROW_HEIGHT = BOX_HEIGHT / 2;
                final int HEADING_PADDING = 3;
                final Color HEADER_BOX_COLOR = new Color(240, 240, 240); // Light gray background
                final Color BORDER_COLOR = Color.DARK_GRAY;

                // Font Sizes for Hierarchy
                final float PRIORITY_FONT_SIZE = 14; // Date, Subject, Dept
                final float SECONDARY_FONT_SIZE = 12; // Slot, Sem, Batch

                // Calculate the box's top-left corner
                int boxY = yPosition - BOX_HEIGHT;
                int boxX = margin;

                // 1. Draw the box background
                contentStream.setNonStrokingColor(HEADER_BOX_COLOR);
                contentStream.addRect(boxX, boxY, BOX_WIDTH, BOX_HEIGHT);
                contentStream.fill();
                contentStream.setNonStrokingColor(Color.BLACK); // Reset for drawing text/lines

                // 2. Draw all internal dividing lines (Borders and Separators)
                contentStream.setStrokingColor(BORDER_COLOR);
                contentStream.setLineWidth(0.5f);

                // --- Horizontal Row Divider (Top Row / Bottom Row) ---
                contentStream.moveTo(boxX, boxY + ROW_HEIGHT);
                contentStream.lineTo(boxX + BOX_WIDTH, boxY + ROW_HEIGHT);

                // --- Vertical Column Dividers ---

                // Define column boundaries based on percentage width (100% total)
                // Row 1: Date (20%) | Subject (50%) | Dept (30%)
                int w1 = (int) (BOX_WIDTH * 0.20);
                int w2 = (int) (BOX_WIDTH * 0.50);
                int w3 = (int) (BOX_WIDTH * 0.30);

                // Row 2: Slot (20%) | Lab No. (40) | Sem (20%) | Batch (20%)
                int w4 = (int) (BOX_WIDTH * 0.20);
                int w5 = (int) (BOX_WIDTH * 0.40);
                int w6 = (int) (BOX_WIDTH * 0.20);
                int w7 = (int) (BOX_WIDTH * 0.20);

                // Column 1 Divider (at 30% width) - Applies to both rows
                contentStream.moveTo(boxX + w1, boxY);
                contentStream.lineTo(boxX + w1, boxY + BOX_HEIGHT);

                // Column 2 Divider (at 30% + 50% = 80% width) - Applies to top row only
                contentStream.moveTo(boxX + w1 + w2, boxY + ROW_HEIGHT);
                contentStream.lineTo(boxX + w1 + w2, boxY + BOX_HEIGHT);

                // Column 3 Divider (at 60% width) - Applies to bottom row only 
                contentStream.moveTo(boxX + w4 + w5, boxY);
                contentStream.lineTo(boxX + w4 + w5, boxY + ROW_HEIGHT);

                // Column 4 Divider (at 60% + 20% = 80% width) - Applies to bottom row only
                contentStream.moveTo(boxX + w4 + w5 + w6, boxY);
                contentStream.lineTo(boxX + w4 + w5 + w6, boxY + ROW_HEIGHT);
                contentStream.stroke();

                // 3. Draw Text (Row 1: Date | Subject | Dept) - HIGH PRIORITY
                float textX;
                float textY1 = boxY + ROW_HEIGHT + HEADING_PADDING;

                // === Column 1: Date ===
                textX = boxX + HEADING_PADDING;
                contentStream.beginText();
                contentStream.setFont(BOLD_FONT, PRIORITY_FONT_SIZE);
                contentStream.setNonStrokingColor(Color.BLACK);
                contentStream.newLineAtOffset(textX, textY1);
                contentStream.showText( group.date);
                contentStream.endText();

                // === Column 2: Subject ===
                textX += w1;
                contentStream.beginText();
                contentStream.setFont(BOLD_FONT, PRIORITY_FONT_SIZE);
                contentStream.setNonStrokingColor(Color.BLACK);
                contentStream.newLineAtOffset(textX+(w2-w1)/2, textY1); //Text Centering 
                contentStream.showText("Sub: " + group.attributes.getOrDefault("Subject", "-"));
                contentStream.endText();

                // === Column 3: Dept ===
                textX += w2;
                contentStream.beginText();
                contentStream.setFont(BOLD_FONT, PRIORITY_FONT_SIZE);
                contentStream.setNonStrokingColor(Color.BLACK);
                contentStream.newLineAtOffset(textX, textY1);
                contentStream.showText("Dept: " + group.attributes.getOrDefault("Department", "-"));
                contentStream.endText();

                // 4. Draw Text (Row 2: Slot | Sem | Batch) - SECONDARY PRIORITY
                float textY2 = boxY + HEADING_PADDING;
                textX = boxX; // Reset X position

                // === Column 4: Slot ===
                contentStream.beginText();
                contentStream.setFont(BOLD_FONT, SECONDARY_FONT_SIZE);
                contentStream.setNonStrokingColor(Color.DARK_GRAY);
                contentStream.newLineAtOffset(textX + HEADING_PADDING, textY2);
                contentStream.showText(group.slot);
                contentStream.endText();

                // === Column 5: Lab Number ===
                textX += w4;
                contentStream.beginText();
                contentStream.setFont(BOLD_FONT, SECONDARY_FONT_SIZE);
                contentStream.setNonStrokingColor(Color.DARK_GRAY);
                contentStream.newLineAtOffset(textX + HEADING_PADDING+ w5/5, textY2); //trying to Center
                contentStream.showText("Lab No: " + group.attributes.getOrDefault("LabName", "-"));
                contentStream.endText();

                // === Column 6: Sem ===
                textX += w5;
                contentStream.beginText();
                contentStream.setFont(BOLD_FONT, SECONDARY_FONT_SIZE);
                contentStream.setNonStrokingColor(Color.DARK_GRAY);
                contentStream.newLineAtOffset(textX + HEADING_PADDING, textY2);
                contentStream.showText("Sem: " + group.attributes.getOrDefault("Sem", "-"));
                contentStream.endText();

                // === Column 6: Batch ===
                textX += w6;
                contentStream.beginText();
                contentStream.setFont(BOLD_FONT, SECONDARY_FONT_SIZE);
                contentStream.setNonStrokingColor(Color.DARK_GRAY);
                contentStream.newLineAtOffset(textX + HEADING_PADDING, textY2);
                contentStream.showText("Batch: " + group.attributes.getOrDefault("Batch", "-"));
                contentStream.endText();

                // 5. Update yPosition to start the table below the heading box
                yPosition -= BOX_HEIGHT + 20; // Move down past the box, plus a small gap

                // Reset stroking color for the main table lines
                contentStream.setStrokingColor(Color.BLACK);
                contentStream.setNonStrokingColor(Color.BLACK);

                // --- Draw Table Headers for the Group ---
                List<String> headerList = new ArrayList<>();
                headerList.add("S.No");
                headerList.add("Login Time");
                headerList.add("USN");
                headerList.add("Name");

                // Add dynamic categories (Sem, Dept, etc.)
                // for (String category : DataPlace.configMap.keySet()) {
                //     headerList.add(category);
                // }
                headerList.add("SysNo");

                headerList.add("Logout Time");

                // HEADERS
                String[] headers = headerList.toArray(new String[0]);

                // Dynamic Width allocation to columns 

                // Define weights for: [S.No, login, USN, Name, SysNo, Logout]
                float[] weights = {1.0f, 2.0f, 3.0f, 4.0f, 1.5f, 2.0f}; 
                int availableWidth = 516; // Total width on A4 page minus margins
                float[] columnWidths = calculateWeightedWidths(weights, availableWidth);

                int headerHeight = drawMultiLineRow(contentStream, yPosition, margin, columnWidths, 23, headers, 
                                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD));
                yPosition -= headerHeight;

                int i=1;
                // --- Draw Group's Records ---
                for (SessionRecord record : group.records) {
                    List<String> rowList = new ArrayList<>();
    
                    // Standard fields
                    rowList.add(String.valueOf(i++));
                    rowList.add(record.getLoginTime().toLocalTime().toString()); 
                    rowList.add(record.getUsn());
                    rowList.add(record.getName());

                    // Dynamic attributes matching the header order
                    // for (String category : DataPlace.configMap.keySet()) {
                    //     rowList.add(record.attributes.getOrDefault(category, "-"));
                    // }
                    rowList.add(record.attributes.getOrDefault("SysNo", "-"));

                    if (record.getLogoutTime() != null) rowList.add(record.getLogoutTime().toLocalTime().toString());
                    else rowList.add("Ongoing");

                    String[] rowData = rowList.toArray(new String[0]);

                    // drawRow(contentStream, yPosition, margin, columnWidths, cellHeight, rowData,
                    //         new PDType1Font(Standard14Fonts.FontName.HELVETICA), Color.BLACK);
                    // yPosition -= cellHeight;

                    int rowHeightUsed = drawMultiLineRow(contentStream, yPosition, margin, columnWidths, 22, rowData, 
                                        new PDType1Font(Standard14Fonts.FontName.HELVETICA));
                    yPosition -= (rowHeightUsed);


                    // Handle pagination within the group if needed
                    if (yPosition < 60) { // 60 is a safe "buffer" for the bottom of the page
                        contentStream.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        contentStream = new PDPageContentStream(document, page);
                        yPosition = (int) page.getMediaBox().getHeight() - margin;

                        // Redraw headers on new page using the NEW method
                        int hHeight = drawMultiLineRow(contentStream, yPosition, margin, columnWidths, 22, headers, 
                                        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD));
                        yPosition -= hHeight;
                    }
                }
                contentStream.close();
            }

            // **CODE TO SAVE THE DOCUMENT**
            document.save(fileToSave);
            document.close();

            // Changed 'table' to 'null'
            JOptionPane.showMessageDialog(null, "Exported to: " + fileToSave.getAbsolutePath(), "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error exporting file: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static int drawMultiLineRow(PDPageContentStream contentStream, int y, int margin, float[] columnWidths, 
                                    int rowHeightPerLine, String[] cells, PDType1Font font) throws IOException {
    
        List<List<String>> wrappedCells = new ArrayList<>();
        int maxLines = 1;

        // 1. Pre-calculate wrapped lines for all cells
        for (int i = 0; i < cells.length; i++) {
            List<String> lines = wrapText(cells[i], columnWidths[i], font, 10);
            wrappedCells.add(lines);
            maxLines = Math.max(maxLines, lines.size());
        }

        int totalRowHeight = maxLines * rowHeightPerLine;
        float nextX = margin;

        // 2. Draw each cell
        for (int i = 0; i < cells.length; i++) {
            // Draw Cell Background & Border
            contentStream.setNonStrokingColor(Color.WHITE);
            contentStream.addRect(nextX, y - totalRowHeight, columnWidths[i], totalRowHeight);
            contentStream.fill();
            
            contentStream.setStrokingColor(Color.BLACK);
            contentStream.addRect(nextX, y - totalRowHeight, columnWidths[i], totalRowHeight);
            contentStream.stroke();

            // 3. Draw Wrapped Text
            contentStream.setNonStrokingColor(Color.BLACK);
            List<String> lines = wrappedCells.get(i);
            for (int j = 0; j < lines.size(); j++) {
                contentStream.beginText();
                contentStream.setFont(font, 10);
                // Move cursor down for each line
                contentStream.newLineAtOffset(nextX + 5, y - ((rowHeightPerLine) * (j + 1)) + 5 );
                contentStream.showText(lines.get(j));
                contentStream.endText();
            }
            nextX += columnWidths[i];
        }
        
        return totalRowHeight; // Return this so the next row knows where to start
    }

    private static List<String> wrapText(String text, float width, PDType1Font font, float fontSize) throws IOException {
        List<String> lines = new ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        
        for (String word : words) {
            String testLine = line.length() == 0 ? word : line.toString() + " " + word;
            
            // Calculate the width of the potential line in PDF points
            float lineWidth = font.getStringWidth(testLine) / 1000 * fontSize;
            
            if (lineWidth > width - 10) { // 10 is padding for cell walls
                lines.add(line.toString());
                line = new StringBuilder(word); // Start new line with the current word
            } else {
                line = new StringBuilder(testLine); // Update the current line
            }
        }
        
        // Add the final remaining line
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    private static float[] calculateWeightedWidths(float[] weights, int availableWidth) {
        float totalWeight = 0;
        for (float w : weights) totalWeight += w;

        float[] widths = new float[weights.length];
        for (int i = 0; i < weights.length; i++) {
            // formula: (column weight / total weight) * total space
            widths[i] = (weights[i] / totalWeight) * availableWidth;
        }
        return widths;
    }
}
