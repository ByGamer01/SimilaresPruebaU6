package com.example;


// =============================================
// IMPORTS: Llibreries necessàries per a Swing
// =============================================

// javax.swing.* → Conté tots els components visuals:
//   JFrame (finestra), JButton (botó), JLabel (etiqueta),
//   JTextField (camp de text), JComboBox (desplegable),
//   JSlider (lliscador), JRadioButton, JCheckBox, JList, etc.
import javax.swing.*;

// javax.swing.event.* → Conté els listeners específics de Swing:
//   DocumentListener (detecta canvis en text),
//   ChangeListener (detecta canvis en sliders),
//   ListSelectionListener, etc.
import javax.swing.event.*;

// java.awt.* → Conté els Layout Managers i classes gràfiques:
//   BorderLayout, GridLayout, FlowLayout,
//   Color, Font, Dimension, etc.
import java.awt.*;

// java.awt.event.* → Conté els listeners generals d'AWT:
//   ActionListener (clics de botó),
//   ItemListener (canvis en checkbox/radio),
//   MouseMotionListener (moviment del ratolí),
//   KeyListener (tecles), MouseEvent, ActionEvent, etc.
import java.awt.event.*;

/**
 * EXERCICI INTEGRADOR: Fitxa de Contacte
 * ========================================
 * 
 * Aquesta aplicació combina els conceptes dels 10 exercicis de preparació:
 * 
 * Ex.1  → JButton + ActionListener      → Comptador de contactes afegits
 * Ex.2  → JTextField + DocumentListener  → Mirall en temps real del nom
 * Ex.3  → JPanel + setBackground(Color)  → Color canvia segons departament
 * Ex.4  → JCheckBox + ItemListener       → Activa/desactiva botó d'afegir
 * Ex.5  → try-catch (NumberFormatExc.)   → Validar que l'edat sigui un número
 * Ex.6  → JList + DefaultListModel       → Llista acumulativa de contactes
 * Ex.7  → JSlider + ChangeListener       → Selector d'anys d'experiència
 * Ex.8  → JRadioButton + ButtonGroup     → Seleccionar modalitat de treball
 * Ex.9  → JComboBox + JOptionPane        → Departament + diàlegs emergents
 * Ex.10 → MouseMotionListener            → Coordenades del ratolí sobre la llista
 * 
 * ESTRUCTURA DE LA FINESTRA (BorderLayout):
 * ┌─────────────────────────────────────┐
 * │  NORTH: Mirall de text + Coordenades│
 * ├─────────────────────────────────────┤
 * │                                     │
 * │  CENTER: Formulari (GridLayout 8x2) │
 * │   - Nom, Edat, Departament          │
 * │   - Slider, RadioButtons, Checkbox  │
 * │   - Color preview, Comptador        │
 * │                                     │
 * ├─────────────────────────────────────┤
 * │  SOUTH: Botons + JList de contactes │
 * └─────────────────────────────────────┘
 */

// La classe EXTENDS JFrame → hereda tot el comportament d'una finestra.
// IMPLEMENTS ActionListener → obliga a tenir el mètode actionPerformed()
//   que es crida quan es fa clic en un botó connectat amb addActionListener(this).
public class FitxaContacte extends JFrame implements ActionListener {

    // ==========================================================
    // ATRIBUTS DE CLASSE (private)
    // ==========================================================
    // Són "private" perquè només els necessitem dins d'aquesta classe.
    // Els declarem aquí (fora del constructor) perquè necessitem
    // accedir-hi des de MÚLTIPLES MÈTODES (constructor, actionPerformed,
    // actualitzarMirall, etc.). Si fossin variables locals dins del
    // constructor, no podríem llegir-les des d'actionPerformed().

    // --- Components d'ENTRADA de dades ---
    private JTextField txtNom;          // Camp on l'usuari escriu el nom
    private JTextField txtEdat;         // Camp on l'usuari escriu l'edat
    private JComboBox<String> cmbDepartament; // Desplegable amb els departaments
    private JSlider sliderExperiencia;  // Lliscador per seleccionar anys d'experiència
    private JLabel lblExperiencia;      // Etiqueta que mostra el valor actual del slider
    private JRadioButton rbPresencial;  // Opció "Presencial"
    private JRadioButton rbRemot;       // Opció "Remot"  
    private JRadioButton rbHibrid;      // Opció "Híbrid"
    private JCheckBox chkActiu;         // Checkbox per marcar si el contacte és actiu

    // --- Components de SORTIDA / visualització ---
    private JLabel lblMirall;           // Mostra en temps real el que s'escriu al nom (ex.2)
    private JLabel lblCoordenades;      // Mostra posició X,Y del ratolí (ex.10)
    private JLabel lblComptador;        // Mostra quants contactes s'han afegit (ex.1)
    private JPanel panelPreview;        // Panell que canvia de color segons departament (ex.3)

    // --- Components de la LLISTA (ex.6) ---
    // DefaultListModel és el "magatzem de dades" que alimenta la JList.
    // Quan afegim elements al model amb addElement(), la JList es refresca sola.
    private DefaultListModel<String> modelLlista;
    private JList<String> llistaContactes;

    // --- Botons d'acció ---
    private JButton btnAfegir;          // Botó per afegir un contacte a la llista
    private JButton btnMostrarFitxa;    // Botó per mostrar la fitxa del contacte seleccionat

    // --- Variable d'estat ---
    // Comptador intern que porta el recompte de contactes afegits (ex.1)
    private int comptador = 0;

    // ==========================================================
    // CONSTRUCTOR: Munta tota la interfície gràfica
    // ==========================================================
    public FitxaContacte() {

        // --- Configuració bàsica de la finestra (JFrame) ---
        this.setTitle("Fitxa de Contacte - Exercici Integrador");
        this.setSize(600, 650);    // Amplada 600px, Alçada 650px
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Tancar app al tancar finestra

        // BorderLayout(5, 5) → Layout principal amb 5px d'espai horitzontal i vertical
        // entre les zones NORTH, CENTER, SOUTH, EAST, WEST
        this.setLayout(new BorderLayout(5, 5));

        // ╔════════════════════════════════════════╗
        // ║  ZONA NORD: Mirall de text + Coordenades ║
        // ╚════════════════════════════════════════╝
        // Usem un JPanel amb GridLayout(2,1) per apilar 2 etiquetes verticalment
        JPanel panelNord = new JPanel(new GridLayout(2, 1));

        // lblMirall → Exercici 2 (Mirall de text)
        // Aquesta etiqueta es va actualitzant en temps real mentre l'usuari escriu
        lblMirall = new JLabel("Escriu el nom i es mostrarà aquí...");
        lblMirall.setFont(new Font("SansSerif", Font.ITALIC, 14)); // Cursiva per distingir-la

        // lblCoordenades → Exercici 10 (Detector de ratolí)
        // Mostra la posició X,Y del ratolí quan es mou sobre la JList
        lblCoordenades = new JLabel("Mou el ratolí sobre la llista: X=0, Y=0");

        panelNord.add(lblMirall);
        panelNord.add(lblCoordenades);
        this.add(panelNord, BorderLayout.NORTH); // Afegim al NORD del BorderLayout

        // ╔════════════════════════════════════════╗
        // ║  ZONA CENTRE: Formulari d'entrada       ║
        // ╚════════════════════════════════════════╝
        // GridLayout(8, 2, 5, 5) → 8 files, 2 columnes, amb 5px d'espai entre cel·les.
        // Cada fila tindrà: [Etiqueta] [Component d'entrada]
        JPanel panelCentre = new JPanel(new GridLayout(8, 2, 5, 5));

        // createTitledBorder → Crea una vora amb un títol visible al voltant del panell
        panelCentre.setBorder(BorderFactory.createTitledBorder("Dades del Contacte"));

        // ---- FILA 1: NOM (amb DocumentListener) ----
        // Exercici 2: Mirall de text en temps real
        panelCentre.add(new JLabel("Nom:"));
        txtNom = new JTextField();

        // DocumentListener escolta QUALSEVOL canvi al contingut del JTextField:
        //   - insertUpdate()  → quan s'escriu un caràcter nou
        //   - removeUpdate()  → quan s'esborra un caràcter
        //   - changedUpdate() → quan canvia l'estil (poc freqüent en JTextField)
        //
        // IMPORTANT: s'afegeix al DOCUMENT del camp, no directament al JTextField.
        //   Per això fem txtNom.getDocument().addDocumentListener(...)
        //   i NO txtNom.addDocumentListener(...)  ← AIXÒ NO EXISTEIX!
        //
        // NOTA: Els 3 mètodes han de retornar void (no String ni res).
        //   Això és un contracte de la interfície DocumentListener que no es pot canviar.
        txtNom.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { actualitzarMirall(); }
            public void removeUpdate(DocumentEvent e)  { actualitzarMirall(); }
            public void changedUpdate(DocumentEvent e)  { actualitzarMirall(); }
        });
        panelCentre.add(txtNom);

        // ---- FILA 2: EDAT (validació amb try-catch al actionPerformed) ----
        // Exercici 5: Sumadora Express → validar que el text sigui un número
        // Aquí només creem el camp. La validació es fa quan es prem "Afegir".
        panelCentre.add(new JLabel("Edat:"));
        txtEdat = new JTextField();
        panelCentre.add(txtEdat);

        // ---- FILA 3: DEPARTAMENT (JComboBox) ----
        // Exercici 9: Salutació personalitzada (desplegable)
        // JComboBox<String> → Desplegable que conté Strings.
        // Es crea passant un array de Strings al constructor.
        panelCentre.add(new JLabel("Departament:"));
        String[] departaments = {"Vendes", "Enginyeria", "Disseny", "RRHH", "Direcció"};
        cmbDepartament = new JComboBox<>(departaments);

        // Li afegim un ActionListener amb expressió lambda (e -> ...)
        // Això és equivalent a crear una classe anònima que implementa ActionListener.
        // Cada vegada que l'usuari canvia la selecció del combo, es crida
        // actualitzarColorDepartament() per canviar el color del panell preview.
        // Exercici 3: Selector de colors
        cmbDepartament.addActionListener(e -> actualitzarColorDepartament());
        panelCentre.add(cmbDepartament);

        // ---- FILA 4: EXPERIÈNCIA (JSlider + ChangeListener) ----
        // Exercici 7: Selector de font (mida)
        // JSlider(mínim, màxim, valorInicial) → Lliscador de 0 a 30, comença a 5
        panelCentre.add(new JLabel("Anys experiència:"));
        JPanel panelSlider = new JPanel(new BorderLayout()); // Sub-panell per slider + etiqueta
        sliderExperiencia = new JSlider(0, 30, 5);
        sliderExperiencia.setMajorTickSpacing(5);  // Marques grans cada 5 unitats
        sliderExperiencia.setMinorTickSpacing(1);  // Marques petites cada 1 unitat
        sliderExperiencia.setPaintTicks(true);     // Dibuixa les marques
        sliderExperiencia.setPaintLabels(true);    // Dibuixa els números sota les marques
        lblExperiencia = new JLabel("5 anys");

        // ChangeListener → Es dispara cada vegada que el valor del slider canvia.
        // Usem lambda: e -> { ... } en comptes de crear una classe anònima.
        // getValue() retorna el valor actual del slider com a int.
        sliderExperiencia.addChangeListener(e -> {
            lblExperiencia.setText(sliderExperiencia.getValue() + " anys");
        });
        panelSlider.add(sliderExperiencia, BorderLayout.CENTER);
        panelSlider.add(lblExperiencia, BorderLayout.EAST);
        panelCentre.add(panelSlider);

        // ---- FILA 5: MODALITAT (JRadioButton + ButtonGroup) ----
        // Exercici 8: Escollir el Sistema Operatiu
        // ButtonGroup → Agrupa els RadioButtons perquè NOMÉS UN pugui estar seleccionat.
        //   IMPORTANT: El ButtonGroup NO és un component visual. Només gestiona la lògica.
        //   Els RadioButtons s'afegeixen TANT al ButtonGroup (lògica) COM al JPanel (visual).
        panelCentre.add(new JLabel("Modalitat:"));
        JPanel panelRadio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rbPresencial = new JRadioButton("Presencial", true); // true = seleccionat per defecte
        rbRemot = new JRadioButton("Remot");
        rbHibrid = new JRadioButton("Híbrid");

        // Pas 1: Afegir al ButtonGroup (lògica d'exclusió mútua)
        ButtonGroup grupModalitat = new ButtonGroup();
        grupModalitat.add(rbPresencial);
        grupModalitat.add(rbRemot);
        grupModalitat.add(rbHibrid);

        // Pas 2: Afegir al JPanel (perquè es vegin a la pantalla)
        panelRadio.add(rbPresencial);
        panelRadio.add(rbRemot);
        panelRadio.add(rbHibrid);
        panelCentre.add(panelRadio);

        // ---- FILA 6: ACTIU (JCheckBox + ItemListener) ----
        // Exercici 4: L'Interruptor Màgic
        // El checkbox controla si el botó "Afegir" està activat o no.
        panelCentre.add(new JLabel("Estat:"));
        chkActiu = new JCheckBox("Contacte actiu");
        chkActiu.setSelected(true); // Per defecte està marcat

        // ItemListener → Es dispara quan l'estat del checkbox canvia (marcat/desmarcat).
        // chkActiu.isSelected() retorna true si està marcat, false si no.
        // btnAfegir.setEnabled(true/false) → activa o desactiva el botó.
        // Un botó desactivat es veu gris i no es pot clicar.
        chkActiu.addItemListener(e -> {
            btnAfegir.setEnabled(chkActiu.isSelected());
        });
        panelCentre.add(chkActiu);

        // ---- FILA 7: PREVIEW DE COLOR (JPanel amb setBackground) ----
        // Exercici 3: Selector de colors
        // Aquest panell canvia de color quan es selecciona un departament diferent.
        // new Color(R, G, B) → Crea un color amb valors RGB de 0 a 255.
        panelCentre.add(new JLabel("Color dept:"));
        panelPreview = new JPanel();
        panelPreview.setBackground(new Color(70, 130, 180)); // Blau per defecte (Vendes)
        panelCentre.add(panelPreview);

        // ---- FILA 8: COMPTADOR (JLabel actualitzat per codi) ----
        // Exercici 1: Comptador de clics
        // Cada vegada que s'afegeix un contacte, incrementem el comptador.
        panelCentre.add(new JLabel("Contactes afegits:"));
        lblComptador = new JLabel("0");
        lblComptador.setFont(new Font("SansSerif", Font.BOLD, 16));
        panelCentre.add(lblComptador);

        // Afegim tot el formulari al CENTRE del BorderLayout
        this.add(panelCentre, BorderLayout.CENTER);

        // ╔════════════════════════════════════════╗
        // ║  ZONA SUD: Botons + Llista de contactes ║
        // ╚════════════════════════════════════════╝
        JPanel panelSud = new JPanel(new BorderLayout(5, 5));
        panelSud.setBorder(BorderFactory.createTitledBorder("Accions i Llista"));

        // --- Botons d'acció ---
        // FlowLayout → Els components es col·loquen un al costat de l'altre, centrats.
        JPanel panelBotons = new JPanel(new FlowLayout());
        btnAfegir = new JButton("Afegir Contacte");
        btnMostrarFitxa = new JButton("Mostrar Fitxa");

        // addActionListener(this) → Quan es fa clic, es crida el mètode
        // actionPerformed() d'AQUESTA classe (this).
        // El text del botó es converteix en el "ActionCommand" que usem
        // dins d'actionPerformed per saber QUIN botó s'ha premut.
        btnAfegir.addActionListener(this);
        btnMostrarFitxa.addActionListener(this);

        panelBotons.add(btnAfegir);
        panelBotons.add(btnMostrarFitxa);
        panelSud.add(panelBotons, BorderLayout.NORTH);

        // --- Llista de contactes (ex.6) ---
        // DefaultListModel → És el "magatzem" de dades de la llista.
        //   - addElement("text") → Afegeix un element
        //   - getElementAt(index) → Obté l'element a la posició indicada
        //   - remove(index) → Elimina un element
        // JList → Component visual que mostra el contingut del model.
        //   Quan modifiquem el model, la JList s'actualitza automàticament.
        // JScrollPane → Embolcalla la JList per afegir barres de desplaçament
        //   si la llista és massa llarga per cabre a la pantalla.
        modelLlista = new DefaultListModel<>();
        llistaContactes = new JList<>(modelLlista);
        JScrollPane scrollLlista = new JScrollPane(llistaContactes);
        scrollLlista.setPreferredSize(new Dimension(580, 120)); // Mida preferida del scroll

        // --- MouseMotionListener sobre la llista (ex.10) ---
        // MouseMotionAdapter → Classe adaptadora que implementa MouseMotionListener.
        //   Usem Adapter en comptes de Listener perquè Adapter ens permet
        //   sobreescriure NOMÉS els mètodes que ens interessen (mouseMoved).
        //   Si usàvem MouseMotionListener directament, hauríem d'implementar
        //   TOTS els mètodes (mouseMoved + mouseDragged), encara que no els usem.
        //
        // mouseMoved() → Es crida cada vegada que el ratolí es mou sobre el component.
        //   e.getX() i e.getY() retornen les coordenades relatives al component.
        llistaContactes.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                lblCoordenades.setText("Ratolí sobre la llista: X=" + e.getX() + ", Y=" + e.getY());
            }
        });

        panelSud.add(scrollLlista, BorderLayout.CENTER);
        this.add(panelSud, BorderLayout.SOUTH); // Afegim al SUD del BorderLayout

        // --- Configuració final de la finestra ---
        this.setLocationRelativeTo(null); // Centra la finestra a la pantalla
        this.setVisible(true);            // IMPORTANT: Sempre al final! Fa visible la finestra
    }

    // ==========================================================
    // MÈTODE AUXILIAR: actualitzarMirall() → Exercici 2
    // ==========================================================
    // Es crida des del DocumentListener cada vegada que el text del nom canvia.
    // Llegeix el contingut actual de txtNom i l'escriu a lblMirall.
    // És un mètode SEPARAT per mantenir el codi net i reutilitzable
    // (els 3 mètodes del DocumentListener criden el mateix lloc).
    private void actualitzarMirall() {
        String text = txtNom.getText();
        if (text.isEmpty()) {
            lblMirall.setText("Escriu el nom i es mostrarà aquí...");
        } else {
            lblMirall.setText("✏ " + text);
        }
    }

    // ==========================================================
    // MÈTODE AUXILIAR: actualitzarColorDepartament() → Exercici 3
    // ==========================================================
    // Es crida des de l'ActionListener del JComboBox.
    // Llegeix el departament seleccionat i canvia el color del panelPreview.
    // getSelectedItem() retorna un Object, per això fem casting a (String).
    // setBackground(new Color(R, G, B)) → Canvia el color de fons del panell.
    private void actualitzarColorDepartament() {
        String dept = (String) cmbDepartament.getSelectedItem();
        switch (dept) {
            case "Vendes":      panelPreview.setBackground(new Color(70, 130, 180));  break; // Blau
            case "Enginyeria":  panelPreview.setBackground(new Color(60, 179, 113));  break; // Verd
            case "Disseny":     panelPreview.setBackground(new Color(218, 112, 214)); break; // Violeta
            case "RRHH":        panelPreview.setBackground(new Color(255, 165, 0));   break; // Taronja
            case "Direcció":    panelPreview.setBackground(new Color(220, 20, 60));   break; // Vermell
        }
    }

    // ==========================================================
    // MÈTODE AUXILIAR: obtenirModalitat() → Exercici 8
    // ==========================================================
    // Comprova quin JRadioButton està seleccionat i retorna el seu text.
    // isSelected() retorna true si el RadioButton està actiu.
    // Com que estan dins d'un ButtonGroup, només un pot estar seleccionat alhora.
    private String obtenirModalitat() {
        if (rbPresencial.isSelected()) return "Presencial";
        if (rbRemot.isSelected())      return "Remot";
        if (rbHibrid.isSelected())     return "Híbrid";
        return "No seleccionada"; // Cas per defecte (no hauria de passar mai)
    }

    // ==========================================================
    // CONTROLADOR PRINCIPAL: actionPerformed()
    // ==========================================================
    // Aquest mètode es crida AUTOMÀTICAMENT quan es fa clic en
    // QUALSEVOL botó que tingui addActionListener(this).
    // 
    // Com podem saber quin botó s'ha premut?
    //   evt.getActionCommand() → Retorna el TEXT del botó (ex: "Afegir Contacte").
    //   Amb equals() comparem el text per decidir quina acció fer.
    //
    // FLUX:
    //   1. L'usuari fa clic en un botó
    //   2. Java crida actionPerformed(evt) automàticament
    //   3. Llegim evt.getActionCommand() per saber quin botó
    //   4. Executem el codi corresponent amb if/else if
    @Override
    public void actionPerformed(ActionEvent evt) {
        String comando = evt.getActionCommand();

        // ════════════════════════════════════
        // ACCIÓ: AFEGIR CONTACTE
        // ════════════════════════════════════
        if (comando.equals("Afegir Contacte")) {

            // Pas 1: Validar que el nom no estigui buit
            // trim() → Elimina espais al principi i al final del text
            //   Exemple: "  Joan  ".trim() → "Joan"
            //   Això evita que l'usuari posi només espais i es consideri vàlid.
            String nom = txtNom.getText().trim();
            if (nom.isEmpty()) {
                // JOptionPane.showMessageDialog() → Mostra un diàleg emergent (finestra popup)
                // Paràmetres:
                //   1. this → Component pare (la nostra finestra). El diàleg es centra sobre ella.
                //   2. "missatge" → Text que es mostra dins del diàleg
                //   3. "títol" → Text de la barra superior del diàleg
                //   4. Tipus → Defineix la icona que es mostra:
                //      - WARNING_MESSAGE → Icona d'advertència groga ⚠
                //      - ERROR_MESSAGE → Icona d'error vermella ✕
                //      - INFORMATION_MESSAGE → Icona d'informació blava ℹ
                JOptionPane.showMessageDialog(this,
                    "El nom no pot estar buit!",
                    "Error de validació", JOptionPane.WARNING_MESSAGE);
                return; // IMPORTANT: return atura l'execució del mètode AQUÍ.
                        // Si no posem return, continuaria executant el codi d'abaix
                        // i intentaria afegir un contacte sense nom.
            }

            // Pas 2: Validar l'edat amb try-catch → Exercici 5
            // Integer.parseInt("text") → Converteix un String a int.
            //   Si el text NO és un número (ex: "abc", "", "12.5"),
            //   llança NumberFormatException (una excepció).
            //
            // ESTRUCTURA DEL TRY-CATCH:
            //   try {
            //       // Codi que pot fallar
            //   } catch (TipusExcepció variable) {
            //       // Codi que s'executa SI falla
            //   }
            //
            // Si el codi dins del try funciona bé → salta el catch.
            // Si el codi dins del try llança excepció → entra al catch.
            int edat;
            try {
                edat = Integer.parseInt(txtEdat.getText().trim());

                // Validació addicional: si és número però fora de rang
                // throw new → Llancem MANUALMENT una excepció.
                //   Això fa que el programa "salti" al catch directament.
                if (edat < 0 || edat > 120) {
                    throw new NumberFormatException("Fora de rang");
                }
            } catch (NumberFormatException e) {
                // Aquí arriben TOTES les excepcions de tipus NumberFormatException:
                //   - Si l'usuari va escriure "abc" → parseInt falla
                //   - Si l'usuari va escriure "-5" → el throw manual ens porta aquí
                JOptionPane.showMessageDialog(this,
                    "L'edat ha de ser un número vàlid entre 0 i 120!",
                    "Error numèric", JOptionPane.ERROR_MESSAGE);
                return; // Aturem l'execució si hi ha error
            }

            // Pas 3: Recollir les dades dels altres components
            // getSelectedItem() retorna Object → fem (String) per convertir-lo
            String dept = (String) cmbDepartament.getSelectedItem();
            int exp = sliderExperiencia.getValue();   // Valor actual del slider (int)
            String modalitat = obtenirModalitat();     // Cridem el nostre mètode auxiliar

            // Pas 4: Construir la línia de text amb totes les dades
            // Concatenem amb + per crear un String únic que s'afegirà a la llista
            String linia = nom + " | " + edat + " anys | " + dept
                         + " | " + exp + "a exp | " + modalitat;

            // Pas 5: Afegir a la llista → Exercici 6
            // addElement() afegeix un nou element al final del DefaultListModel.
            // La JList detecta automàticament el canvi i es refresca a pantalla.
            modelLlista.addElement(linia);

            // Pas 6: Incrementar i mostrar el comptador → Exercici 1
            comptador++;  // comptador = comptador + 1
            // String.valueOf(int) → Converteix un int a String
            //   Necessari perquè setText() de JLabel espera un String, no un int.
            lblComptador.setText(String.valueOf(comptador));

            // Pas 7: Avís especial per a Direcció → Exercici 9
            // Similar a l'avís de "Terror" de l'examen de pel·lícules.
            // equals() compara el CONTINGUT de dos Strings (no usar == per Strings!)
            if (dept.equals("Direcció")) {
                JOptionPane.showMessageDialog(this,
                    "⚠ Contacte de Direcció afegit. Requereix aprovació addicional.",
                    "Avís", JOptionPane.INFORMATION_MESSAGE);
            }

            // Pas 8: Netejar els camps per al pròxim contacte
            // setText("") → Posa el contingut del camp a buit
            txtNom.setText("");
            txtEdat.setText("");

        // ════════════════════════════════════
        // ACCIÓ: MOSTRAR FITXA
        // ════════════════════════════════════
        } else if (comando.equals("Mostrar Fitxa")) {

            // getSelectedIndex() → Retorna l'índex (posició) de l'element
            //   seleccionat a la JList (0 = primer, 1 = segon, etc.)
            //   Si NO hi ha cap element seleccionat, retorna -1.
            int index = llistaContactes.getSelectedIndex();

            if (index == -1) {
                // No hi ha cap contacte seleccionat → avisar l'usuari
                JOptionPane.showMessageDialog(this,
                    "Selecciona un contacte de la llista primer!",
                    "Cap selecció", JOptionPane.WARNING_MESSAGE);
            } else {
                // getElementAt(index) → Obté l'String guardat a la posició indicada
                String fitxa = modelLlista.getElementAt(index);
                JOptionPane.showMessageDialog(this,
                    "📋 FITXA DEL CONTACTE:\n\n" + fitxa,
                    "Fitxa", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    // ==========================================================
    // MÈTODE MAIN: Punt d'entrada de l'aplicació
    // ==========================================================
    // new FitxaContacte() → Crea una instància, executa el constructor,
    // que munta tota la interfície i crida setVisible(true) al final.
    public static void main(String[] args) {
        new FitxaContacte();
    }
}