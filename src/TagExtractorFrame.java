//darnell baldwin
import javax.swing.*;
import java.io.*;
import java.util.*;
import java.awt.*;
import java.awt.event.*;
public class TagExtractorFrame extends JFrame {
    JFileChooser chooser = new JFileChooser();
    JTextArea wordOutput = new JTextArea();
    JScrollPane wordPane = new JScrollPane(wordOutput);
    JLabel file = new JLabel("you need to select a file");
    File selectFile;
    File stopWordFile;
    Set<String> wordStopArray = new HashSet<>();

    public TagExtractorFrame() {
        setSize(900, 800);
        setTitle("Tag Extractor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        JPanel bottomButtonPanel = new JPanel();
        JButton textSelectButton = new JButton("Select text");
        JButton stopWordSelectButton = new JButton("Select stop Word");
        bottomButtonPanel.add(textSelectButton);
        bottomButtonPanel.add(stopWordSelectButton);

        add(bottomButtonPanel, BorderLayout.SOUTH);
        add(wordPane, BorderLayout.CENTER);
        add(file, BorderLayout.NORTH);
        setVisible(true);
        stopWordSelectButton.addActionListener(ev -> {
            if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                stopWordFile = chooser.getSelectedFile();
                wordStopArray.clear();
                try (Scanner stopScanner = new Scanner(stopWordFile)) {
                    while (stopScanner.hasNextLine()) {
                        wordStopArray.add(stopScanner.nextLine().trim().toLowerCase());
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null, "Error reading stop words: " + ex.getMessage());
                }
                wordOutput.append("stop words from: " + stopWordFile.getName() + "\n");
            }
        });
        textSelectButton.addActionListener(e -> {
            if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                selectFile = chooser.getSelectedFile();
                file.setText("Extracting from: " + selectFile.getName());
                wordOutput.setText("");
                Map<String, Integer> wordsMap = new HashMap<>();
                try (Scanner textFileScannerDisplay = new Scanner(selectFile)) {
                    while (textFileScannerDisplay.hasNext()) {
                        String words = textFileScannerDisplay.next().replaceAll("\\W", "").toLowerCase();
                        if (!words.isEmpty() && !wordStopArray.contains(words)) {
                            wordsMap.put(words, wordsMap.getOrDefault(words, 0) + 1);
                        }
                    }
                } catch (FileNotFoundException ex) {
                    throw new RuntimeException(ex);
                }
                for (Map.Entry<String, Integer> entry : wordsMap.entrySet()) {
                    wordOutput.append(entry.getKey() + " : " + entry.getValue() + "\n");
                }
            }
        });
    }
}



