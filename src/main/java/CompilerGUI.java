import com.mycompany.compilation.CompilationError;
import com.mycompany.compilation.LexicalAnalyzer;
import com.mycompany.compilation.SyntaxAnalyzer;
import com.mycompany.compilation.Token;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;

public class CompilerGUI extends JFrame {
    private JTextArea codeArea;
    private JTextArea tokensArea;
    private JTextArea parseTreeArea;
    private JTextArea errorsArea;
    private JLabel statusLabel;
    private JButton compileButton;
    private JButton openButton;
    private JButton clearButton;
    private JButton saveButton;
    private File currentFile;
    
    public CompilerGUI() {
        setTitle("Mini-Compilateur JavaScript");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Fond blanc pour tout
        getContentPane().setBackground(Color.WHITE);
        
        initComponents();
        
        setVisible(true);
    }
    
    private void initComponents() {
        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Centre - Split pane
        JSplitPane splitPane = createCenterPanel();
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        // Footer avec status
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(79, 70, 229), 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        // Titre
        JLabel titleLabel = new JLabel("Mini-Compilateur JavaScript");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(79, 70, 229));
        
        JLabel subtitleLabel = new JLabel("Instruction: do/while - Mersel Melissa - Université A/Mira de Béjaia");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(107, 114, 128));
        
        JPanel titlePanel = new JPanel(new BorderLayout(5, 5));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.CENTER);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        openButton = createStyledButton("Ouvrir Fichier", new Color(59, 130, 246));
        compileButton = createStyledButton("Compiler", new Color(79, 70, 229));
        clearButton = createStyledButton("Effacer", new Color(239, 68, 68));
        saveButton = createStyledButton("Sauvegarder", new Color(34, 197, 94));
        
        openButton.addActionListener(e -> openFile());
        compileButton.addActionListener(e -> compile());
        clearButton.addActionListener(e -> clearAll());
        saveButton.addActionListener(e -> saveFile());
        
        buttonPanel.add(openButton);
        buttonPanel.add(compileButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);
        
        panel.add(titlePanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JSplitPane createCenterPanel() {
        // Panel gauche - Code source
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBackground(Color.WHITE);
        
        JLabel codeLabel = new JLabel("Code Source JavaScript:");
        codeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        codeLabel.setForeground(new Color(31, 41, 55));
        
        codeArea = new JTextArea();
        codeArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        codeArea.setBackground(new Color(249, 250, 251));
        codeArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        codeArea.setLineWrap(false);
        codeArea.setText("// Exemple de code JavaScript\n" +
                        "var age = 15 ;\n" +
                        "var compteur = 0 ;\n\n" +
                        "do {\n" +
                        "  compteur = compteur + 1 ;\n" +
                        "  if ( age < 18 ) {\n" +
                        "    age = age + 1 ;\n" +
                        "  } else {\n" +
                        "    age = 20 ;\n" +
                        "  }\n" +
                        "} while ( compteur < 3 ) ;\n\n" +
                        "mersel melissa");
        
        JScrollPane codeScroll = new JScrollPane(codeArea);
        codeScroll.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 2));
        
        leftPanel.add(codeLabel, BorderLayout.NORTH);
        leftPanel.add(codeScroll, BorderLayout.CENTER);
        
        // Panel droit - Résultats
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBackground(Color.WHITE);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Onglet Tokens
        tokensArea = createResultArea();
        JScrollPane tokensScroll = new JScrollPane(tokensArea);
        tokensScroll.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 2));
        tabbedPane.addTab("Tokens", tokensScroll);
        
        // Onglet Arbre Syntaxique
        parseTreeArea = createResultArea();
        JScrollPane treeScroll = new JScrollPane(parseTreeArea);
        treeScroll.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 2));
        tabbedPane.addTab("Arbre Syntaxique", treeScroll);
        
        // Onglet Erreurs
        errorsArea = createResultArea();
        errorsArea.setForeground(new Color(220, 38, 38));
        JScrollPane errorsScroll = new JScrollPane(errorsArea);
        errorsScroll.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 2));
        tabbedPane.addTab("Erreurs", errorsScroll);
        
        rightPanel.add(tabbedPane, BorderLayout.CENTER);
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(600);
        splitPane.setBackground(Color.WHITE);
        splitPane.setBorder(null);
        
        return splitPane;
    }
    
    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        statusLabel = new JLabel("Prêt à compiler");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(107, 114, 128));
        
        JLabel infoLabel = new JLabel("Règle: Chaque token doit être suivi de #");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        infoLabel.setForeground(new Color(156, 163, 175));
        
        panel.add(statusLabel, BorderLayout.WEST);
        panel.add(infoLabel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JTextArea createResultArea() {
        JTextArea area = new JTextArea();
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBackground(new Color(249, 250, 251));
        area.setBorder(new EmptyBorder(10, 10, 10, 10));
        area.setEditable(false);
        area.setLineWrap(false);
        return area;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(140, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Effet hover
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void openFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Fichiers JavaScript (*.js, *.txt)", "js", "txt"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            currentFile = fileChooser.getSelectedFile();
            try {
                BufferedReader reader = new BufferedReader(new FileReader(currentFile));
                StringBuilder content = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
                reader.close();
                
                codeArea.setText(content.toString());
                statusLabel.setText("Fichier chargé: " + currentFile.getName());
                statusLabel.setForeground(new Color(34, 197, 94));
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la lecture du fichier:\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void saveFile() {
        if (currentFile == null) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("Fichiers JavaScript (*.js)", "js"));
            
            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                currentFile = fileChooser.getSelectedFile();
                if (!currentFile.getName().endsWith(".js")) {
                    currentFile = new File(currentFile.getAbsolutePath() + ".js");
                }
            } else {
                return;
            }
        }
        
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile));
            writer.write(codeArea.getText());
            writer.close();
            
            statusLabel.setText("Fichier sauvegardé: " + currentFile.getName());
            statusLabel.setForeground(new Color(34, 197, 94));
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Erreur lors de la sauvegarde du fichier:\n" + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void compile() {
        String sourceCode = codeArea.getText();
        
        if (sourceCode.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Veuillez entrer du code source à compiler.",
                "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Effacer les résultats précédents
        tokensArea.setText("");
        parseTreeArea.setText("");
        errorsArea.setText("");
        
        statusLabel.setText("Compilation en cours...");
        statusLabel.setForeground(new Color(251, 191, 36));
        
        // Analyse lexicale
        LexicalAnalyzer lexer = new LexicalAnalyzer(sourceCode);
        lexer.analyze();
        
        List<Token> tokens = lexer.getTokens();
        List<CompilationError> lexicalErrors = lexer.getErrors();
        
        // Afficher les tokens
        StringBuilder tokensText = new StringBuilder();
        tokensText.append("TOKENS RECONNUS (").append(tokens.size()).append(")\n");
        
        
        for (Token token : tokens) {
            tokensText.append(token.toString()).append("\n");
        }
        
        if (tokens.isEmpty() && lexicalErrors.isEmpty()) {
            tokensText.append("Aucun token trouvé.\n");
        }
        
        tokensArea.setText(tokensText.toString());
        
        // Afficher les erreurs lexicales
        StringBuilder errorsText = new StringBuilder();
        errorsText.append("ERREURS DE COMPILATION\n");
        
        
        if (!lexicalErrors.isEmpty()) {
            errorsText.append("--- ERREURS LEXICALES (").append(lexicalErrors.size()).append(") ---\n\n");
            for (CompilationError error : lexicalErrors) {
                errorsText.append(error.toString()).append("\n");
            }
            errorsText.append("\n");
        }
        
        // Analyse syntaxique si pas d'erreurs lexicales
        if (lexicalErrors.isEmpty() && !tokens.isEmpty()) {
            SyntaxAnalyzer parser = new SyntaxAnalyzer(tokens);
            parser.analyze();
            
            List<CompilationError> syntaxErrors = parser.getErrors();
            
            // Afficher l'arbre syntaxique
            StringBuilder treeText = new StringBuilder();
            treeText.append("ARBRE SYNTAXIQUE\n");
            
            treeText.append(parser.getParseTree());
            parseTreeArea.setText(treeText.toString());
            
            // Afficher les erreurs syntaxiques
            if (!syntaxErrors.isEmpty()) {
                errorsText.append("--- ERREURS SYNTAXIQUES (").append(syntaxErrors.size()).append(") ---\n\n");
                for (CompilationError error : syntaxErrors) {
                    errorsText.append(error.toString()).append("\n");
                }
            }
            
            // Résultat final
            int totalErrors = lexicalErrors.size() + syntaxErrors.size();
            if (totalErrors == 0) {
                errorsText.append("\nCOMPILATION RÉUSSIE !\n");
                errorsText.append("Le programme est syntaxiquement correct.\n");
                statusLabel.setText(" Compilation réussie - 0 erreur");
                statusLabel.setForeground(new Color(34, 197, 94));
            } else {
                errorsText.append("\n COMPILATION ÉCHOUÉE\n");
                errorsText.append("Nombre total d'erreurs: ").append(totalErrors).append("\n");
                statusLabel.setText(" Compilation échouée - " + totalErrors + " erreur(s)");
                statusLabel.setForeground(new Color(239, 68, 68));
            }
        } else if (!lexicalErrors.isEmpty()) {
            errorsText.append("L'analyse syntaxique n'a pas été effectuée\n");
            errorsText.append("en raison d'erreurs lexicales.\n");
            statusLabel.setText(" Erreurs lexicales détectées - " + lexicalErrors.size() + " erreur(s)");
            statusLabel.setForeground(new Color(239, 68, 68));
        }
        
        errorsArea.setText(errorsText.toString());
    }
    
    private void clearAll() {
        int result = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vraiment tout effacer ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            codeArea.setText("");
            tokensArea.setText("");
            parseTreeArea.setText("");
            errorsArea.setText("");
            currentFile = null;
            statusLabel.setText("Prêt à compiler");
            statusLabel.setForeground(new Color(107, 114, 128));
        }
    }
    
    public static void main(String[] args) {
        // Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new CompilerGUI());
    }
}