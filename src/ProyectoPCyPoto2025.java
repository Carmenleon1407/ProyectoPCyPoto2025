package com.mycompany.proyectopcypoto2025;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.locks.*;
import javax.swing.*;

public class ProyectoPCyPoto2025 extends JFrame {
    // -------------------- Menús --------------------
    private JMenu archivo, synch, problemas, deadlock, problemaFinal;
    private JMenuItem abrir, guardar, nuevo, cerrar;
    private JMenuItem mutex, semaforos, variable, monitores, barreras;
    private JMenuItem procon, filosofos, barbero, fumadores, lecesc;
    private JMenuItem deadlockEjecutar, deadlockEditar, deadlockResolver;
    private JMenuItem pfEjecutar, pfEditar, pfInfo;

    // -------------------- Paneles --------------------
    private JPanel panelDerecho;  // lienzo
    private JPanel panelIzquierdo; // tarjetas de problemas
    private JPanel panelGrafos; // Panel para mostrar grafos de los problemas
    private JPanel panelGraficas; // Panel para mostrar gráficas dinámicas

    // -------------------- Lienzo: nodos/flechas (tuyo) --------------------
    private JPopupMenu menuPanel;
    private int procesoCount = 1, recursoCount = 1;
    private List<Nodo> nodos = new ArrayList<>();
    private List<Flecha> flechas = new ArrayList<>();
    private Nodo nodoSeleccionado = null;
    
    // -------------------- Grafo actual --------------------
    private GrafoPanel grafoActual = null;

    // ======== Clases para Productor–Consumidor ========
    static class Agua { @SuppressWarnings("unused") private final int id; Agua(int id){this.id=id;} }
    static class TanqueAgua {
        private final int capacidad = 20;
        private final ArrayList<Agua> pila = new ArrayList<>();
        private int contador = 0;

        synchronized void agregarAgua() { if (pila.size() < capacidad) { pila.add(new Agua(++contador)); notifyAll(); } }
        synchronized void retirarAgua() { if (!pila.isEmpty()) { pila.remove(pila.size()-1); notifyAll(); } }

        synchronized void agregarAguaBloq() throws InterruptedException {
            while (pila.size() >= capacidad) wait();
            pila.add(new Agua(++contador)); notifyAll();
        }
        synchronized void retirarAguaBloq() throws InterruptedException {
            while (pila.isEmpty()) wait();
            pila.remove(pila.size()-1); notifyAll();
        }

        synchronized List<Agua> getContenido(){ return new ArrayList<>(pila); }
        synchronized int size(){ return pila.size(); }
        int getCapacidad(){ return capacidad; }
    }
    static class PanelTanque extends JPanel {
        private final TanqueAgua tanque;
        private float nivelAnimado = 0;
        
        PanelTanque(TanqueAgua t){
            this.tanque=t;
            setPreferredSize(new Dimension(300, 950));
            setOpaque(true);
            setBackground(new Color(115,115,115));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) { synchronized (tanque) { tanque.retirarAgua(); } repaint(); }
                    if (SwingUtilities.isRightMouseButton(e)) { synchronized (tanque) { tanque.agregarAgua(); } repaint(); }
                }
            });
            
            // Timer para animación suave
            new javax.swing.Timer(30, e -> {
                float targetNivel;
                synchronized (tanque) {
                    targetNivel = tanque.size();
                }
                // Interpolación suave
                if (Math.abs(nivelAnimado - targetNivel) > 0.1f) {
                    nivelAnimado += (targetNivel - nivelAnimado) * 0.15f;
                    repaint();
                }
            }).start();
        }
        
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int X=100, Y=20, W=100, H=800;
            
            // Sombra del tanque
            g2.setColor(new Color(0,0,0,30));
            g2.fillRect(X+5,Y+5,W,H);
            
            // Tanque
            g2.setColor(new Color(220,220,220));
            g2.fillRect(X,Y,W,H);
            g2.setColor(Color.BLACK);
            g2.drawRect(X,Y,W,H);

            int nivel;
            synchronized (tanque){ nivel = tanque.size(); }
            int altura = H / tanque.getCapacidad();

            // Agua con gradiente y efecto de onda
            int nivelActual = (int)nivelAnimado;
            for (int i=0; i < nivelActual; i++){
                int y = Y + H - (i+1)*altura + 2;
                // Gradiente de azul
                int blue = 180 + (i * 40 / tanque.getCapacidad());
                float alpha = 0.8f + (float)(Math.sin(System.currentTimeMillis() / 500.0 + i) * 0.1f);
                g2.setColor(new Color(70, 120, Math.min(255, blue), (int)(alpha * 255)));
                g2.fillRect(X+4, y, W-8, altura-4);
            }
            
            // Efecto de superficie del agua con ondas
            if (nivelActual > 0) {
                int surfaceY = Y + H - nivelActual*altura + 2;
                g2.setColor(new Color(150, 200, 255, 180));
                for (int x = 0; x < W-8; x += 2) {
                    int wave = (int)(Math.sin((x + System.currentTimeMillis() / 200.0)) * 2);
                    g2.fillRect(X+4+x, surfaceY + wave, 2, 3);
                }
            }
            
            g2.setColor(new Color(70,120,220));
            for (int i=0;i<nivel;i++){
                int y = Y + H - (i+1)*altura + 2;
                g2.fillRect(X+4, y, W-8, altura-4);
            }
            g2.setColor(Color.WHITE);
            g2.drawString("Nivel: " + nivel + " / " + tanque.getCapacidad(), X+10, Y+H+20);
        }
    }

    // ======== Constructor ========
    public ProyectoPCyPoto2025() {
        setSize(1400, 800);
        setTitle("Proyecto Programación Concurrente y Paralela Otoño 2025");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---- Menú ----
        JMenuBar barra = new JMenuBar();

        archivo = new JMenu("Archivo");
        nuevo = new JMenuItem("Nuevo");
        abrir = new JMenuItem("Abrir");
        guardar = new JMenuItem("Guardar");
        cerrar = new JMenuItem("Cerrar");
        archivo.add(nuevo); archivo.add(abrir); archivo.add(guardar); archivo.add(cerrar);
        barra.add(archivo);

        synch = new JMenu("Synch");
        mutex = new JMenuItem("Mutex");
        semaforos = new JMenuItem("Semáforos");
        variable = new JMenuItem("Variable de condición");
        monitores = new JMenuItem("Monitores");
        barreras = new JMenuItem("Barreras");
        synch.add(mutex); synch.add(semaforos); synch.add(variable); synch.add(monitores); synch.add(barreras);
        barra.add(synch);

        // ---- Problemas ----
        problemas = new JMenu("Problemas");
        procon    = new JMenuItem("Productor - Consumidor");
        filosofos = new JMenuItem("Cena de los filósofos");
        barbero   = new JMenuItem("Barbero dormilón");
        fumadores = new JMenuItem("Fumadores");
        lecesc    = new JMenuItem("Escritores - Lectores");
        JMenuItem borrar = new JMenuItem("Borrar problemas");

        problemas.add(procon);
        problemas.add(filosofos);
        problemas.add(barbero);
        problemas.add(fumadores);
        problemas.add(lecesc);
        problemas.addSeparator();
        problemas.add(borrar);
        barra.add(problemas);
        
        // ---- Menú Deadlock ----
        deadlock = new JMenu("Deadlock");
        deadlockEjecutar = new JMenuItem("Ejecutar");
        deadlockEditar = new JMenuItem("Editar");
        deadlockResolver = new JMenuItem("Resolver");
        
        deadlock.add(deadlockEjecutar);
        deadlock.add(deadlockEditar);
        deadlock.add(deadlockResolver);
        barra.add(deadlock);
        
        // ---- Menú Problema Final ----
        problemaFinal = new JMenu("Problema Final");
        pfEjecutar = new JMenuItem("Ejecutar");
        pfEditar = new JMenuItem("Editar");
        pfInfo = new JMenuItem("Información");
        
        problemaFinal.add(pfEjecutar);
        problemaFinal.add(pfEditar);
        problemaFinal.add(pfInfo);
        barra.add(problemaFinal);

        // ---- Listeners de Synch ----
        mutex.addActionListener(e -> cargarMutex());
        semaforos.addActionListener(e -> cargarSemaforos());
        variable.addActionListener(e -> cargarVariableCondicion());
        monitores.addActionListener(e -> cargarMonitores());
        barreras.addActionListener(e -> cargarBarreras());
        
        // ---- Listeners de Deadlock ----
        deadlockEjecutar.addActionListener(e -> ejecutarDeadlock());
        deadlockEditar.addActionListener(e -> editarDeadlock());
        deadlockResolver.addActionListener(e -> resolverDeadlock());
        
        // ---- Listeners de Problema Final ----
        pfEjecutar.addActionListener(e -> ejecutarProblemaFinal());
        pfEditar.addActionListener(e -> editarProblemaFinal());
        pfInfo.addActionListener(e -> infoProblemaFinal());

        setJMenuBar(barra);

        // ---- Panel Izquierdo: Problemas ----
        panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.setPreferredSize(new Dimension(450, 0));
        panelIzquierdo.setBackground(new Color(115,115,115));
        panelIzquierdo.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 2), 
            "Problemas",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            Color.WHITE
        ));

        // ---- Panel Derecho Superior: Grafos ----
        panelGrafos = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (grafoActual != null) {
                    Graphics2D g2d=(Graphics2D)g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    grafoActual.dibujar(g2d, getWidth(), getHeight());
                }
            }
        };
        panelGrafos.setPreferredSize(new Dimension(0, 450));
        panelGrafos.setBackground(new Color(45,45,45));
        
        // Timer para animar los grafos
        new javax.swing.Timer(30, e -> panelGrafos.repaint()).start();
        
        panelGrafos.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 2), 
            "Grafos",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            Color.WHITE
        ));
        
        // Reasignar panelDerecho para referencia en otras partes del código
        panelDerecho = panelGrafos;

        // ---- Panel Derecho Inferior: Gráficas ----
        panelGraficas = new JPanel(new BorderLayout());
        panelGraficas.setBackground(new Color(60,60,60));
        panelGraficas.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 2), 
            "Gráficas",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            Color.WHITE
        ));
        
        JScrollPane scrollGraficas = new JScrollPane(panelGraficas);
        scrollGraficas.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollGraficas.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // ---- Panel Derecho Combinado ----
        JPanel panelDerechoCombinado = new JPanel(new BorderLayout());
        panelDerechoCombinado.add(panelGrafos, BorderLayout.NORTH);
        panelDerechoCombinado.add(scrollGraficas, BorderLayout.CENTER);

        // ---- Agregar paneles al frame principal ----
        add(panelIzquierdo, BorderLayout.WEST);
        add(panelDerechoCombinado, BorderLayout.CENTER);

        // ---- Menú contextual del lienzo ----
        menuPanel = new JPopupMenu();
        JMenuItem agregarProceso = new JMenuItem("Proceso");
        JMenuItem agregarRecurso = new JMenuItem("Recurso");
        JMenuItem salir = new JMenuItem("Salir");
        menuPanel.add(agregarProceso); menuPanel.add(agregarRecurso); menuPanel.add(salir);
        panelDerecho.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e){ if (e.isPopupTrigger()) menuPanel.show(panelDerecho,e.getX(),e.getY()); }
            @Override
            public void mouseReleased(MouseEvent e){ if (e.isPopupTrigger()) menuPanel.show(panelDerecho,e.getX(),e.getY()); }
        });
        agregarProceso.addActionListener(e -> {
            Point p = panelDerecho.getMousePosition(); if (p==null) p=new Point(100,100);
            Nodo n = new Nodo("P"+procesoCount++, "", 0, true);
            n.setBounds(p.x,p.y,60,60); nodos.add(n); panelDerecho.add(n); panelDerecho.repaint();
        });
        agregarRecurso.addActionListener(e -> {
            Point p = panelDerecho.getMousePosition(); if (p==null) p=new Point(200,100);
            Nodo n = new Nodo("R"+recursoCount++, "", 0, false);
            n.setBounds(p.x,p.y,60,60); nodos.add(n); panelDerecho.add(n); panelDerecho.repaint();
        });
        salir.addActionListener(e -> System.exit(0));

        // ---- Listeners de Problemas ----
        procon.addActionListener(e -> cargarTanque());
        filosofos.addActionListener(e -> cargarFilosofos());
        barbero.addActionListener(e -> cargarBarbero());
        fumadores.addActionListener(e -> cargarFumadores());
        lecesc.addActionListener(e -> cargarLectoresEscritores());
        borrar.addActionListener(e -> {
            grafoActual = null;
            panelGrafos.repaint();
            panelIzquierdo.removeAll();
            panelIzquierdo.add(new JPanel(){{
                setBackground(new Color(115,115,115));
            }}, BorderLayout.CENTER);
            panelIzquierdo.revalidate();
            panelIzquierdo.repaint();
        });
    }

    // ======== TÉCNICAS DE SINCRONIZACIÓN ========
    
    // ---- Mutex ----
    private void cargarMutex() {
        grafoActual = null;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        top.setBackground(new Color(115,115,115));
        JLabel titulo = new JLabel("Mutex (Mutual Exclusion)");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        top.add(titulo);
        cont.add(top, BorderLayout.NORTH);

        MutexPanel panel = new MutexPanel();
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        // ========== Gráficas Dinámicas para Mutex ==========
        DataSeries serieThread1 = new DataSeries("Thread 1 en sección crítica", new Color(100, 200, 255), 200);
        DataSeries serieThread2 = new DataSeries("Thread 2 en sección crítica", new Color(255, 100, 150), 200);
        DataSeries serieContador = new DataSeries("Contador", new Color(100, 255, 100), 200);
        
        LineChartPanel graficaThread1 = new LineChartPanel(serieThread1, "Thread 1");
        graficaThread1.setYRange(0, 1.2);
        
        LineChartPanel graficaThread2 = new LineChartPanel(serieThread2, "Thread 2");
        graficaThread2.setYRange(0, 1.2);
        
        LineChartPanel graficaContador = new LineChartPanel(serieContador, "Contador (incrementos)");
        graficaContador.setYRange(0, 100);
        
        ChartCarouselPanel carruselMutex = new ChartCarouselPanel();
        carruselMutex.agregarGrafica(graficaThread1);
        carruselMutex.agregarGrafica(graficaThread2);
        carruselMutex.agregarGrafica(graficaContador);
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselMutex, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();

        MutexSim sim = new MutexSim(panel);
        
        // Thread para actualizar gráficas
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    serieThread1.agregarPunto(panel.criticalSectionOwner == 1 ? 1.0 : 0.0);
                    serieThread2.agregarPunto(panel.criticalSectionOwner == 2 ? 1.0 : 0.0);
                    serieContador.agregarPunto(panel.contador);
                } catch (InterruptedException ignored) {}
            }
        }).start();
        
        sim.start();
    }

    static class MutexPanel extends JPanel {
        private volatile int thread1Pos = 0;
        private volatile int thread2Pos = 0;
        private volatile boolean mutex1Held = false;
        private volatile boolean mutex2Held = false;
        private volatile int criticalSectionOwner = 0; // 0=nadie, 1=thread1, 2=thread2
        private volatile int contador = 0;

        MutexPanel() {
            setPreferredSize(new Dimension(400, 500));
            setOpaque(true);
            setBackground(new Color(115,115,115));
            
            new javax.swing.Timer(50, e -> repaint()).start();
        }

        void setThread1Pos(int pos) { thread1Pos = pos; }
        void setThread2Pos(int pos) { thread2Pos = pos; }
        void setMutex1Held(boolean held) { mutex1Held = held; }
        void setMutex2Held(boolean held) { mutex2Held = held; }
        void setCriticalOwner(int owner) { criticalSectionOwner = owner; }
        void incrementContador() { contador++; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Sección crítica en el centro
            int csX = getWidth()/2 - 60;
            int csY = 150;
            g2.setColor(criticalSectionOwner == 0 ? new Color(100,100,100) : 
                       criticalSectionOwner == 1 ? new Color(100,200,255) : new Color(255,100,150));
            g2.fillRect(csX, csY, 120, 100);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Sección Crítica", csX + 10, csY - 10);
            g2.drawString("Contador: " + contador, csX + 15, csY + 50);

            // Thread 1 (arriba)
            int t1Y = 50 + thread1Pos;
            g2.setColor(mutex1Held ? new Color(255,200,100) : new Color(100,200,255));
            g2.fillOval(csX + 45, t1Y, 30, 30);
            g2.setColor(Color.BLACK);
            g2.drawString("T1", csX + 52, t1Y + 20);
            if (mutex1Held) {
                g2.setColor(Color.YELLOW);
                g2.drawString("🔒", csX + 35, t1Y + 15);
            }

            // Thread 2 (abajo)
            int t2Y = 350 - thread2Pos;
            g2.setColor(mutex2Held ? new Color(255,200,100) : new Color(255,100,150));
            g2.fillOval(csX + 45, t2Y, 30, 30);
            g2.setColor(Color.BLACK);
            g2.drawString("T2", csX + 52, t2Y + 20);
            if (mutex2Held) {
                g2.setColor(Color.YELLOW);
                g2.drawString("🔒", csX + 35, t2Y + 15);
            }

            // Leyenda
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString("Mutex garantiza que solo un thread acceda a la vez", 20, 400);
            g2.drawString("🔒 = Thread tiene el mutex", 20, 420);
            g2.drawString("Operaciones: lock() / unlock()", 20, 440);
        }
    }

    static class MutexSim {
        private final MutexPanel view;
        private final ReentrantLock mutex = new ReentrantLock();
        private volatile boolean running = true;

        MutexSim(MutexPanel view) {
            this.view = view;
        }

        void start() {
            Thread t1 = new Thread(() -> {
                try {
                    while (running) {
                        // Fase 1: Acercarse
                        for (int i = 0; i <= 100; i += 5) {
                            view.setThread1Pos(i);
                            Thread.sleep(50);
                        }

                        // Fase 2: Adquirir mutex
                        mutex.lock();
                        view.setMutex1Held(true);
                        view.setCriticalOwner(1);
                        Thread.sleep(200);

                        // Fase 3: Sección crítica
                        for (int i = 0; i < 5; i++) {
                            view.incrementContador();
                            Thread.sleep(100);
                        }

                        // Fase 4: Liberar mutex
                        view.setMutex1Held(false);
                        view.setCriticalOwner(0);
                        mutex.unlock();

                        // Fase 5: Regresar
                        for (int i = 100; i >= 0; i -= 5) {
                            view.setThread1Pos(i);
                            Thread.sleep(50);
                        }

                        Thread.sleep(500);
                    }
                } catch (InterruptedException ignored) {}
            });

            Thread t2 = new Thread(() -> {
                try {
                    while (running) {
                        Thread.sleep(300); // Desfase inicial

                        for (int i = 0; i <= 100; i += 5) {
                            view.setThread2Pos(i);
                            Thread.sleep(50);
                        }

                        mutex.lock();
                        view.setMutex2Held(true);
                        view.setCriticalOwner(2);
                        Thread.sleep(200);

                        for (int i = 0; i < 5; i++) {
                            view.incrementContador();
                            Thread.sleep(100);
                        }

                        view.setMutex2Held(false);
                        view.setCriticalOwner(0);
                        mutex.unlock();

                        for (int i = 100; i >= 0; i -= 5) {
                            view.setThread2Pos(i);
                            Thread.sleep(50);
                        }

                        Thread.sleep(500);
                    }
                } catch (InterruptedException ignored) {}
            });

            t1.start();
            t2.start();
        }
    }

    // ---- Semáforos ----
    private void cargarSemaforos() {
        grafoActual = null;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        top.setBackground(new Color(115,115,115));
        JLabel titulo = new JLabel("Semáforos (Semaphore)");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        top.add(titulo);
        cont.add(top, BorderLayout.NORTH);

        SemaforoPanel panel = new SemaforoPanel();
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        // ========== Gráficas Dinámicas para Semáforos ==========
        DataSeries seriePermisosLibres = new DataSeries("Permisos disponibles", new Color(100, 200, 120), 200);
        DataSeries serieThreadsActivos = new DataSeries("Threads activos", new Color(100, 150, 255), 200);
        
        LineChartPanel graficaPermisos = new LineChartPanel(seriePermisosLibres, "Permisos disponibles");
        graficaPermisos.setYRange(0, 3.5);
        
        LineChartPanel graficaThreads = new LineChartPanel(serieThreadsActivos, "Threads usando el semáforo");
        graficaThreads.setYRange(0, 6);
        
        ChartCarouselPanel carruselSemaforo = new ChartCarouselPanel();
        carruselSemaforo.agregarGrafica(graficaPermisos);
        carruselSemaforo.agregarGrafica(graficaThreads);
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselSemaforo, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();

        SemaforoSim sim = new SemaforoSim(panel);
        
        // Thread para actualizar gráficas
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    seriePermisosLibres.agregarPunto(panel.permits);
                    int activos = 0;
                    for (boolean active : panel.threadActive) {
                        if (active) activos++;
                    }
                    serieThreadsActivos.agregarPunto(activos);
                } catch (InterruptedException ignored) {}
            }
        }).start();
        
        sim.start();
    }

    static class SemaforoPanel extends JPanel {
        private volatile int permits = 3;
        private final boolean[] threadActive = new boolean[5];
        private final Color[] threadColors = {
            new Color(255,100,100),
            new Color(100,255,100),
            new Color(100,100,255),
            new Color(255,255,100),
            new Color(255,100,255)
        };

        SemaforoPanel() {
            setPreferredSize(new Dimension(400, 500));
            setOpaque(true);
            setBackground(new Color(115,115,115));
            
            new javax.swing.Timer(50, e -> repaint()).start();
        }

        void setPermits(int p) { permits = p; }
        void setThreadActive(int id, boolean active) { threadActive[id] = active; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();

            // Semáforo en el centro
            g2.setColor(new Color(80,80,80));
            g2.fillRect(w/2 - 80, 150, 160, 120);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Semáforo", w/2 - 45, 140);
            g2.drawString("Permisos: " + permits + "/3", w/2 - 50, 210);

            // Slots
            for (int i = 0; i < 3; i++) {
                g2.setColor(i < permits ? new Color(100,200,100) : new Color(200,100,100));
                g2.fillRect(w/2 - 60 + i*40, 230, 30, 30);
                g2.setColor(Color.BLACK);
                g2.drawRect(w/2 - 60 + i*40, 230, 30, 30);
            }

            // Threads
            int startY = 320;
            for (int i = 0; i < 5; i++) {
                g2.setColor(threadActive[i] ? threadColors[i].brighter() : threadColors[i].darker());
                g2.fillOval(50 + i*70, startY, 40, 40);
                g2.setColor(Color.WHITE);
                g2.drawString("T" + i, 62 + i*70, startY + 25);
                
                if (threadActive[i]) {
                    g2.setColor(Color.YELLOW);
                    g2.drawString("⚡", 45 + i*70, startY + 15);
                }
            }

            // Leyenda
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString("Semáforo controla acceso con permisos limitados (3)", 20, 400);
            g2.drawString("Verde = Permisos disponibles | Rojo = Sin permisos", 20, 420);
            g2.drawString("Operaciones: acquire() / release()", 20, 440);
        }
    }

    static class SemaforoSim {
        private final SemaforoPanel view;
        private final java.util.concurrent.Semaphore semaphore = new java.util.concurrent.Semaphore(3);
        private volatile boolean running = true;

        SemaforoSim(SemaforoPanel view) {
            this.view = view;
        }

        void start() {
            for (int i = 0; i < 5; i++) {
                final int id = i;
                new Thread(() -> {
                    try {
                        Random rnd = new Random();
                        while (running) {
                            Thread.sleep(1000 + rnd.nextInt(2000));
                            
                            semaphore.acquire();
                            view.setThreadActive(id, true);
                            view.setPermits(semaphore.availablePermits());
                            
                            Thread.sleep(800 + rnd.nextInt(1200));
                            
                            view.setThreadActive(id, false);
                            semaphore.release();
                            view.setPermits(semaphore.availablePermits());
                        }
                    } catch (InterruptedException ignored) {}
                }).start();
            }
        }
    }

    // ---- Variable de Condición ----
    private void cargarVariableCondicion() {
        grafoActual = null;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        top.setBackground(new Color(115,115,115));
        JLabel titulo = new JLabel("Variable de Condición (Condition)");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        top.add(titulo);
        cont.add(top, BorderLayout.NORTH);

        CondicionPanel panel = new CondicionPanel();
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        // ========== Gráficas Dinámicas para Variable de Condición ==========
        DataSeries serieValor = new DataSeries("Valor de la variable", new Color(100, 200, 120), 200);
        DataSeries serieEsperandoThreads = new DataSeries("Threads esperando", new Color(255, 150, 100), 200);
        
        LineChartPanel graficaValor = new LineChartPanel(serieValor, "Valor (objetivo: ≥10)");
        graficaValor.setYRange(0, 15);
        
        LineChartPanel graficaEsperando = new LineChartPanel(serieEsperandoThreads, "Threads bloqueados");
        graficaEsperando.setYRange(0, 5);
        
        ChartCarouselPanel carruselCondicion = new ChartCarouselPanel();
        carruselCondicion.agregarGrafica(graficaValor);
        carruselCondicion.agregarGrafica(graficaEsperando);
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselCondicion, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();

        CondicionSim sim = new CondicionSim(panel);
        
        // Thread para actualizar gráficas
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    serieValor.agregarPunto(panel.valorRecurso);
                    serieEsperandoThreads.agregarPunto(panel.threadsEsperando);
                } catch (InterruptedException ignored) {}
            }
        }).start();
        
        sim.start();
    }

    static class CondicionPanel extends JPanel {
        private volatile boolean condicionCumplida = false;
        private volatile int threadsEsperando = 0;
        private volatile int valorRecurso = 0;

        CondicionPanel() {
            setPreferredSize(new Dimension(400, 500));
            setOpaque(true);
            setBackground(new Color(115,115,115));
            
            new javax.swing.Timer(50, e -> repaint()).start();
        }

        void setCondicionCumplida(boolean c) { condicionCumplida = c; }
        void setThreadsEsperando(int n) { threadsEsperando = n; }
        void setValorRecurso(int v) { valorRecurso = v; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();

            // Condición
            g2.setColor(condicionCumplida ? new Color(100,200,100) : new Color(200,100,100));
            g2.fillRoundRect(w/2 - 100, 80, 200, 60, 20, 20);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Condición: valor >= 10", w/2 - 75, 110);
            g2.drawString("Estado: " + (condicionCumplida ? "CUMPLIDA ✓" : "NO CUMPLIDA ✗"), w/2 - 80, 130);

            // Recurso
            g2.setColor(new Color(150,150,200));
            g2.fillRect(w/2 - 60, 170, 120, 50);
            g2.setColor(Color.BLACK);
            g2.drawString("Recurso: " + valorRecurso, w/2 - 40, 200);

            // Threads esperando
            g2.setColor(Color.WHITE);
            g2.drawString("Threads esperando: " + threadsEsperando, w/2 - 70, 250);
            
            int startX = w/2 - (threadsEsperando * 25);
            for (int i = 0; i < threadsEsperando; i++) {
                g2.setColor(new Color(255,200,100));
                g2.fillOval(startX + i*50, 270, 30, 30);
                g2.setColor(Color.BLACK);
                g2.drawString("💤", startX + i*50 + 5, 290);
            }

            // Leyenda
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString("Variable de condición: threads esperan hasta que condición sea verdadera", 20, 350);
            g2.drawString("💤 = Thread bloqueado esperando (await)", 20, 370);
            g2.drawString("Cuando condición se cumple: signal() / signalAll()", 20, 390);
            g2.drawString("Operaciones: await(), signal(), signalAll()", 20, 410);
        }
    }

    static class CondicionSim {
        private final CondicionPanel view;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition condition = lock.newCondition();
        private volatile int valor = 0;
        private volatile int waiting = 0;

        CondicionSim(CondicionPanel view) {
            this.view = view;
        }

        void start() {
            // Threads consumidores (esperan condición)
            for (int i = 0; i < 3; i++) {
                new Thread(() -> {
                    try {
                        while (true) {
                            Thread.sleep(1500);
                            
                            lock.lock();
                            try {
                                waiting++;
                                updateView();
                                
                                while (valor < 10) {
                                    condition.await();
                                }
                                
                                waiting--;
                                valor -= 10;
                                updateView();
                            } finally {
                                lock.unlock();
                            }
                        }
                    } catch (InterruptedException ignored) {}
                }).start();
            }

            // Thread productor (modifica valor y señala)
            new Thread(() -> {
                try {
                    Random rnd = new Random();
                    while (true) {
                        Thread.sleep(800 + rnd.nextInt(400));
                        
                        lock.lock();
                        try {
                            valor += rnd.nextInt(3) + 1;
                            updateView();
                            
                            if (valor >= 10) {
                                condition.signalAll();
                            }
                        } finally {
                            lock.unlock();
                        }
                    }
                } catch (InterruptedException ignored) {}
            }).start();
        }

        private void updateView() {
            view.setValorRecurso(valor);
            view.setCondicionCumplida(valor >= 10);
            view.setThreadsEsperando(waiting);
        }
    }

    // ---- Monitores ----
    private void cargarMonitores() {
        grafoActual = null;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        top.setBackground(new Color(115,115,115));
        JLabel titulo = new JLabel("Monitores (synchronized)");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        top.add(titulo);
        cont.add(top, BorderLayout.NORTH);

        MonitorPanel panel = new MonitorPanel();
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        // ========== Gráficas Dinámicas para Monitores ==========
        DataSeries serieThreadsEsperando = new DataSeries("Threads esperando", new Color(100, 150, 255), 200);
        DataSeries serieMonitorOcupado = new DataSeries("Monitor ocupado", new Color(255, 100, 100), 200);
        
        LineChartPanel graficaCola = new LineChartPanel(serieThreadsEsperando, "Threads en espera del monitor");
        graficaCola.setYRange(0, 5);
        
        LineChartPanel graficaMonitor = new LineChartPanel(serieMonitorOcupado, "Monitor activo");
        graficaMonitor.setYRange(0, 1.2);
        
        ChartCarouselPanel carruselMonitor = new ChartCarouselPanel();
        carruselMonitor.agregarGrafica(graficaCola);
        carruselMonitor.agregarGrafica(graficaMonitor);
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselMonitor, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();

        MonitorSim sim = new MonitorSim(panel);
        
        // Thread para actualizar gráficas
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    serieThreadsEsperando.agregarPunto(panel.threadsEsperando);
                    serieMonitorOcupado.agregarPunto(panel.threadDentro >= 0 ? 1.0 : 0.0);
                } catch (InterruptedException ignored) {}
            }
        }).start();
        
        sim.start();
    }

    static class MonitorPanel extends JPanel {
        private volatile int threadDentro = -1;
        private volatile int threadsEsperando = 0;
        private volatile int operaciones = 0;

        MonitorPanel() {
            setPreferredSize(new Dimension(400, 500));
            setOpaque(true);
            setBackground(new Color(115,115,115));
            
            new javax.swing.Timer(50, e -> repaint()).start();
        }

        void setThreadDentro(int t) { threadDentro = t; }
        void setThreadsEsperando(int n) { threadsEsperando = n; }
        void incrementarOps() { operaciones++; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();

            // Monitor (objeto sincronizado)
            g2.setColor(threadDentro >= 0 ? new Color(200,100,100) : new Color(100,100,100));
            g2.fillRoundRect(w/2 - 100, 120, 200, 150, 20, 20);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Monitor (synchronized)", w/2 - 90, 110);
            
            if (threadDentro >= 0) {
                g2.setColor(Color.YELLOW);
                g2.fillOval(w/2 - 20, 160, 40, 40);
                g2.setColor(Color.BLACK);
                g2.drawString("T" + threadDentro, w/2 - 8, 185);
                g2.setColor(Color.WHITE);
                g2.drawString("Thread " + threadDentro + " ejecutando", w/2 - 70, 230);
            } else {
                g2.setColor(Color.WHITE);
                g2.drawString("Vacío", w/2 - 20, 185);
            }

            g2.drawString("Operaciones: " + operaciones, w/2 - 60, 255);

            // Cola de espera
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawString("Cola de espera: " + threadsEsperando, w/2 - 60, 300);
            
            for (int i = 0; i < Math.min(threadsEsperando, 8); i++) {
                g2.setColor(new Color(100,150,255));
                g2.fillOval(50 + i*40, 320, 30, 30);
                g2.setColor(Color.BLACK);
                g2.drawString("T", 60 + i*40, 340);
            }

            // Leyenda
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString("Monitor: sincronización mediante synchronized en Java", 20, 390);
            g2.drawString("Solo un thread puede ejecutar métodos synchronized a la vez", 20, 410);
            g2.drawString("Otros threads esperan en cola automáticamente", 20, 430);
            g2.drawString("Operaciones: wait() / notify() / notifyAll()", 20, 450);
        }
    }

    static class MonitorSim {
        private final MonitorPanel view;
        private final Monitor monitor = new Monitor();

        static class Monitor {
            private int waiting = 0;
            
            synchronized void ejecutar(int threadId) throws InterruptedException {
                Thread.sleep(500);
            }
            
            synchronized void incrementWaiting() { waiting++; }
            synchronized void decrementWaiting() { waiting--; }
            synchronized int getWaiting() { return waiting; }
        }

        MonitorSim(MonitorPanel view) {
            this.view = view;
        }

        void start() {
            for (int i = 0; i < 5; i++) {
                final int id = i;
                new Thread(() -> {
                    try {
                        Random rnd = new Random();
                        while (true) {
                            Thread.sleep(rnd.nextInt(1000));
                            
                            monitor.incrementWaiting();
                            view.setThreadsEsperando(monitor.getWaiting());
                            
                            monitor.ejecutar(id);
                            
                            monitor.decrementWaiting();
                            view.setThreadDentro(id);
                            view.incrementarOps();
                            
                            Thread.sleep(400);
                            
                            view.setThreadDentro(-1);
                            view.setThreadsEsperando(monitor.getWaiting());
                        }
                    } catch (InterruptedException ignored) {}
                }).start();
            }
        }
    }

    // ---- Barreras ----
    private void cargarBarreras() {
        grafoActual = null;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        top.setBackground(new Color(115,115,115));
        JLabel titulo = new JLabel("Barreras (CyclicBarrier)");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        top.add(titulo);
        cont.add(top, BorderLayout.NORTH);

        BarreraPanel panel = new BarreraPanel();
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        // ========== Gráficas Dinámicas para Barreras ==========
        DataSeries serieThreadsEsperando = new DataSeries("Threads esperando", new Color(255, 150, 100), 200);
        DataSeries serieCiclos = new DataSeries("Ciclos completados", new Color(100, 200, 120), 200);
        
        LineChartPanel graficaEsperando = new LineChartPanel(serieThreadsEsperando, "Threads esperando en barrera");
        graficaEsperando.setYRange(0, 5);
        
        LineChartPanel graficaCiclos = new LineChartPanel(serieCiclos, "Ciclos completados");
        graficaCiclos.setYRange(0, 50);
        
        ChartCarouselPanel carruselBarrera = new ChartCarouselPanel();
        carruselBarrera.agregarGrafica(graficaEsperando);
        carruselBarrera.agregarGrafica(graficaCiclos);
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselBarrera, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();

        BarreraSim sim = new BarreraSim(panel);
        
        // Thread para actualizar gráficas
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    serieThreadsEsperando.agregarPunto(panel.threadsEsperando);
                    serieCiclos.agregarPunto(panel.ciclosCompletados);
                } catch (InterruptedException ignored) {}
            }
        }).start();
        
        sim.start();
    }

    static class BarreraPanel extends JPanel {
        private final boolean[] threadEnBarrera = new boolean[4];
        private volatile int threadsEsperando = 0;
        private volatile int ciclosCompletados = 0;
        private volatile boolean liberando = false;

        BarreraPanel() {
            setPreferredSize(new Dimension(400, 500));
            setOpaque(true);
            setBackground(new Color(115,115,115));
            
            new javax.swing.Timer(50, e -> repaint()).start();
        }

        void setThreadEnBarrera(int id, boolean enBarrera) { 
            threadEnBarrera[id] = enBarrera; 
        }
        
        void setThreadsEsperando(int n) { threadsEsperando = n; }
        void setCiclosCompletados(int c) { ciclosCompletados = c; }
        void setLiberando(boolean l) { liberando = l; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();

            // Barrera
            int barreraY = 200;
            g2.setColor(liberando ? new Color(100,255,100) : new Color(200,100,100));
            g2.fillRect(w/2 - 150, barreraY - 10, 300, 20);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("BARRERA", w/2 - 35, barreraY + 5);
            
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString("Esperando: " + threadsEsperando + "/4", w/2 - 45, barreraY - 20);

            // Threads
            int[] threadY = new int[4];
            for (int i = 0; i < 4; i++) {
                int baseY = threadEnBarrera[i] ? barreraY - 50 : 80;
                threadY[i] = baseY;
                
                Color threadColor = threadEnBarrera[i] ? new Color(255,200,100) : new Color(100,150,255);
                g2.setColor(threadColor);
                g2.fillOval(50 + i*80, threadY[i], 40, 40);
                g2.setColor(Color.WHITE);
                g2.drawString("T" + i, 62 + i*80, threadY[i] + 25);
                
                // Línea al barrera si está esperando
                if (threadEnBarrera[i]) {
                    g2.setColor(Color.YELLOW);
                    g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
                    g2.drawLine(70 + i*80, threadY[i] + 40, 70 + i*80, barreraY - 10);
                    g2.setStroke(new BasicStroke(1));
                }
            }

            // Área de ejecución (después de barrera)
            g2.setColor(new Color(80,80,80));
            g2.fillRect(50, barreraY + 40, 300, 80);
            g2.setColor(Color.WHITE);
            g2.drawString("Zona de ejecución sincronizada", w/2 - 100, barreraY + 80);

            // Estadísticas
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString("Ciclos completados: " + ciclosCompletados, 50, 350);

            // Leyenda
            g2.drawString("Barrera: todos los threads deben llegar antes de continuar", 20, 380);
            g2.drawString("Cuando los 4 threads llegan, barrera se libera (verde)", 20, 400);
            g2.drawString("Operaciones: await() - espera en barrera hasta que todos lleguen", 20, 420);
            g2.drawString("CyclicBarrier: se puede reusar en ciclos", 20, 440);
        }
    }

    static class BarreraSim {
        private final BarreraPanel view;
        private final java.util.concurrent.CyclicBarrier barrier;
        private volatile int ciclos = 0;

        BarreraSim(BarreraPanel view) {
            this.view = view;
            this.barrier = new java.util.concurrent.CyclicBarrier(4, () -> {
                ciclos++;
                view.setCiclosCompletados(ciclos);
                view.setLiberando(true);
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                view.setLiberando(false);
            });
        }

        void start() {
            for (int i = 0; i < 4; i++) {
                final int id = i;
                new Thread(() -> {
                    try {
                        Random rnd = new Random();
                        while (true) {
                            // Trabajo individual
                            Thread.sleep(1000 + rnd.nextInt(2000));
                            
                            // Llegar a la barrera
                            view.setThreadEnBarrera(id, true);
                            view.setThreadsEsperando(barrier.getNumberWaiting() + 1);
                            
                            barrier.await();
                            
                            // Todos liberados
                            Thread.sleep(200);
                            view.setThreadEnBarrera(id, false);
                            view.setThreadsEsperando(0);
                        }
                    } catch (Exception ignored) {}
                }).start();
            }
        }
    }

    // ======== Productor–Consumidor ========
    private void cargarTanque() {
        TanqueAgua tanque = new TanqueAgua();
        
        // Actualizar grafo
        GrafoProductorConsumidor grafo = new GrafoProductorConsumidor();
        grafo.setTanque(tanque);
        grafoActual = grafo;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        // Botones Iniciar/Detener
        JPanel top = new JPanel();
        JButton iniciar = new JButton("Iniciar");
        JButton detener = new JButton("Detener");
        top.add(iniciar);
        top.add(detener);
        cont.add(top, BorderLayout.NORTH);
        
        PanelTanque panelTanque = new PanelTanque(tanque);

        JPanel columna = new JPanel();
        columna.setBackground(new Color(115,115,115));
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));

        JLabel titulo = tituloSeccion("Productor-Consumidor (Mutex)");
        JLabel pie = tituloSeccion("Tanque: 0%");
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.add(panelTanque);

        JPanel seccion = new JPanel(new BorderLayout(8,8));
        seccion.setBackground(new Color(115,115,115));
        seccion.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        seccion.add(titulo, BorderLayout.NORTH);
        seccion.add(centro, BorderLayout.CENTER);
        seccion.add(pie, BorderLayout.SOUTH);

        columna.add(seccion);

        JScrollPane scroller = new JScrollPane(columna,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroller.setBorder(null);
        scroller.getVerticalScrollBar().setUnitIncrement(16);
        
        cont.add(scroller, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        // ========== Gráficas Dinámicas en Panel Derecho ==========
        DataSeries serieTanque = new DataSeries("Nivel del Tanque", new Color(100, 200, 120), 200);
        DataSeries serieProductor = new DataSeries("Productor (1=activo)", new Color(100, 150, 255), 200);
        DataSeries serieConsumidor = new DataSeries("Consumidor (1=activo)", new Color(255, 150, 100), 200);
        
        LineChartPanel graficaTanque = new LineChartPanel(serieTanque, "Nivel del Tanque");
        graficaTanque.setYRange(0, 20);
        
        LineChartPanel graficaProductor = new LineChartPanel(serieProductor, "Actividad del Productor");
        graficaProductor.setYRange(0, 1.2);
        
        LineChartPanel graficaConsumidor = new LineChartPanel(serieConsumidor, "Actividad del Consumidor");
        graficaConsumidor.setYRange(0, 1.2);
        
        ChartCarouselPanel carruselGraficas = new ChartCarouselPanel();
        carruselGraficas.agregarGrafica(graficaTanque);
        carruselGraficas.agregarGrafica(graficaProductor);
        carruselGraficas.agregarGrafica(graficaConsumidor);
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselGraficas, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();

        // Crear threads pero no iniciarlos automáticamente
        Thread[] threads = new Thread[2];
        
        threads[0] = new Thread(() -> {
            try {
                while(true){
                    // Notificar que está intentando producir
                    if (grafo != null) {
                        if (tanque.size() >= tanque.getCapacidad()) {
                            grafo.setProductorBloqueado(true);
                        } else {
                            grafo.setProductorBloqueado(false);
                        }
                    }
                    
                    tanque.agregarAguaBloq();
                    serieProductor.agregarPunto(1.0); // Activo
                    
                    if (grafo != null) {
                        grafo.setProductorActivo(true);
                        grafo.setProductorBloqueado(false);
                    }
                    
                    SwingUtilities.invokeLater(() -> {
                        serieTanque.agregarPunto(tanque.size());
                        panelTanque.repaint();
                        int pct = (int)Math.round(100.0 * tanque.size() / tanque.getCapacidad());
                        pie.setText("Tanque: " + pct + "%");
                    });
                    
                    Thread.sleep(280 + (int)(Math.random()*350));
                    
                    if (grafo != null) {
                        grafo.setProductorActivo(false);
                    }
                    
                    serieProductor.agregarPunto(0.0); // Inactivo
                }
            } catch (InterruptedException ignored) {}
        }, "Productor");

        threads[1] = new Thread(() -> {
            try {
                while(true){
                    // Notificar que está intentando consumir
                    if (grafo != null) {
                        if (tanque.size() == 0) {
                            grafo.setConsumidorBloqueado(true);
                        } else {
                            grafo.setConsumidorBloqueado(false);
                        }
                    }
                    
                    tanque.retirarAguaBloq();
                    serieConsumidor.agregarPunto(1.0); // Activo
                    
                    if (grafo != null) {
                        grafo.setConsumidorActivo(true);
                        grafo.setConsumidorBloqueado(false);
                    }
                    
                    SwingUtilities.invokeLater(() -> {
                        serieTanque.agregarPunto(tanque.size());
                        panelTanque.repaint();
                        int pct = (int)Math.round(100.0 * tanque.size() / tanque.getCapacidad());
                        pie.setText("Tanque: " + pct + "%");
                    });
                    
                    Thread.sleep(420 + (int)(Math.random()*450));
                    
                    if (grafo != null) {
                        grafo.setConsumidorActivo(false);
                    }
                    
                    serieConsumidor.agregarPunto(0.0); // Inactivo
                }
            } catch (InterruptedException ignored) {}
        }, "Consumidor");

        // Listeners de botones
        iniciar.addActionListener(e -> {
            carruselGraficas.limpiarGraficas();
            for (Thread t : threads) {
                if (!t.isAlive()) {
                    t.start();
                }
            }
        });
        
        detener.addActionListener(e -> {
            for (Thread t : threads) {
                t.interrupt();
            }
        });
    }

    private JLabel tituloSeccion(String t){
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setOpaque(true);
        l.setBackground(new Color(235,235,235));
        l.setBorder(BorderFactory.createLineBorder(new Color(200,200,200)));
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        return l;
    }

    // ======== Cena de los Filósofos ========
    private void cargarFilosofos() {
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        JButton iniciar = new JButton("Iniciar");
        JButton detener = new JButton("Detener");
        top.add(iniciar); top.add(detener);
        cont.add(top, BorderLayout.NORTH);

        DiningPanel panel = new DiningPanel(5);
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate(); panelIzquierdo.repaint();

        DiningSim sim = new DiningSim(panel);
        
        // Actualizar grafo con referencia a la simulación
        GrafoFilosofos grafo = new GrafoFilosofos();
        grafo.setSim(sim);
        grafoActual = grafo;
        panelGrafos.repaint();
        
        // ========== Gráficas Dinámicas para Filósofos ==========
        DataSeries[] seriesFilosofos = new DataSeries[5];
        LineChartPanel[] graficasFilosofos = new LineChartPanel[5];
        
        Color[] coloresFilosofos = {
            new Color(255, 100, 100), new Color(100, 200, 255), new Color(100, 255, 100),
            new Color(255, 200, 100), new Color(200, 100, 255)
        };
        
        String[] nombresFilosofos = {"Filósofo 1", "Filósofo 2", "Filósofo 3", "Filósofo 4", "Filósofo 5"};
        
        for (int i = 0; i < 5; i++) {
            seriesFilosofos[i] = new DataSeries(nombresFilosofos[i] + " (comiendo)", coloresFilosofos[i], 200);
            graficasFilosofos[i] = new LineChartPanel(seriesFilosofos[i], "Filósofo " + (i+1));
            graficasFilosofos[i].setYRange(0, 1.2);
        }
        
        ChartCarouselPanel carruselFilosofos = new ChartCarouselPanel();
        for (int i = 0; i < 5; i++) {
            carruselFilosofos.agregarGrafica(graficasFilosofos[i]);
        }
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselFilosofos, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();
        
        iniciar.addActionListener(e -> {
            carruselFilosofos.limpiarGraficas();
            sim.start();
        });
        detener.addActionListener(e -> sim.stop());
        
        // Thread para actualizar gráficas de filósofos
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    for (int i = 0; i < 5; i++) {
                        boolean comiendo = panel.estado[i] == Estado.COMIENDO;
                        seriesFilosofos[i].agregarPunto(comiendo ? 1.0 : 0.0);
                    }
                } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    enum Estado { PENSANDO, HAMBRIENTO, COMIENDO }
    
    // Enum para deadlock - solo PENSANDO y HAMBRIENTO (nunca llegarán a COMIENDO)
    enum EstadoDeadlock { PENSANDO, HAMBRIENTO }

    static class DiningPanel extends JPanel {
        private final int N;
        private final Estado[] estado;
        private final boolean[] tenedor; // tenedor i entre i y (i+1)
        private final float[] animacionComida = new float[5]; // Para animar a los que comen
        private long animTime = 0;

        DiningPanel(int n){
            this.N=n;
            this.estado=new Estado[N]; Arrays.fill(estado, Estado.PENSANDO);
            this.tenedor=new boolean[N];
            setOpaque(true);
            setBackground(new Color(115,115,115));
            
            // Timer para animación continua
            new javax.swing.Timer(50, e -> {
                animTime = System.currentTimeMillis();
                for (int i = 0; i < N; i++) {
                    if (estado[i] == Estado.COMIENDO) {
                        animacionComida[i] = (float)Math.sin(animTime / 200.0 + i);
                    } else {
                        animacionComida[i] = 0;
                    }
                }
                repaint();
            }).start();
        }
        void setEstado(int i, Estado e){ estado[i]=e; repaint(); }
        void setTenedor(int i, boolean enUso){ tenedor[i]=enUso; repaint(); }

        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w=getWidth(), h=getHeight();
            int cx=w/2, cy=h/2, r=Math.min(w,h)/3;

            // mesa con sombra
            g2.setColor(new Color(0,0,0,40));
            g2.fillOval(cx-r-27, cy-r-27, 2*(r+30), 2*(r+30));
            g2.setColor(new Color(60,60,60));
            g2.fillOval(cx-r-30, cy-r-30, 2*(r+30), 2*(r+30));

            // tenedores con brillo
            for(int i=0;i<N;i++){
                double a=2*Math.PI*i/N - Math.PI/2 + Math.PI/N;
                int x1=(int)(cx+(r-18)*Math.cos(a));
                int y1=(int)(cy+(r-18)*Math.sin(a));
                int x2=(int)(cx+(r+18)*Math.cos(a));
                int y2=(int)(cy+(r+18)*Math.sin(a));
                
                if(tenedor[i]) { 
                    // Tenedor en uso - dorado brillante con pulsación
                    float pulse = (float)(0.8f + 0.2f * Math.sin(animTime / 300.0 + i));
                    g2.setColor(new Color(250, 220, (int)(90 * pulse)));
                    g2.setStroke(new BasicStroke(6));
                    g2.drawLine(x1,y1,x2,y2);
                    g2.setColor(new Color(255, 240, 150, 100));
                    g2.setStroke(new BasicStroke(8));
                    g2.drawLine(x1,y1,x2,y2);
                } else { 
                    // Tenedor disponible - gris
                    g2.setColor(new Color(180,180,180)); 
                    g2.setStroke(new BasicStroke(3)); 
                    g2.drawLine(x1,y1,x2,y2);
                }
            }

            // filósofos con animación
            for(int i=0;i<N;i++){
                double a=2*Math.PI*i/N - Math.PI/2;
                int x=(int)(cx+r*Math.cos(a));
                int y=(int)(cy+r*Math.sin(a));
                
                // Offset de animación para filósofos comiendo
                int offsetY = (int)(animacionComida[i] * 3);
                
                Color c;
                int size = 52;
                switch(estado[i]){
                    case HAMBRIENTO -> {
                        c = new Color(255,165,0);
                        // Pulsación para hambriento
                        float pulse = (float)(1.0f + 0.1f * Math.sin(animTime / 200.0 + i));
                        size = (int)(52 * pulse);
                    }
                    case COMIENDO -> {
                        c = new Color(80,200,120);
                        // Efecto de brillo para el que está comiendo
                        g2.setColor(new Color(80,200,120,50));
                        g2.fillOval(x-35,y-35+offsetY,70,70);
                    }
                    default -> c = new Color(200,200,200);
                }
                
                // Sombra
                g2.setColor(new Color(0,0,0,40));
                g2.fillOval(x-size/2+2,y-size/2+2+offsetY,size,size);
                
                // Cuerpo del filósofo
                g2.setColor(c);
                g2.fillOval(x-size/2,y-size/2+offsetY,size,size);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(x-size/2,y-size/2+offsetY,size,size);
                
                // Etiqueta
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString("F"+i, x-6, y+40);
                
                // Emoji o indicador de estado
                String emoji = switch(estado[i]){
                    case PENSANDO -> "💭";
                    case HAMBRIENTO -> "😫";
                    case COMIENDO -> "🍝";
                };
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                g2.drawString(emoji, x-8, y+6+offsetY);
            }
        }
    }

    static class DiningSim {
        private final int N=5;
        private final DiningPanel view;
        private final Estado[] state = new Estado[N];
        private final ReentrantLock lock = new ReentrantLock(true);
        private final Condition[] self = new Condition[N];
        private final Thread[] th = new Thread[N];
        private volatile boolean running=false;

        DiningSim(DiningPanel view){
            this.view=view;
            Arrays.fill(state, Estado.PENSANDO);
            for(int i=0;i<N;i++){
                self[i]=lock.newCondition();
                final int id=i;
                th[i]=new Thread(() -> loop(id), "Filosofo-"+id);
            }
        }
        private int IZQ(int i){ return (i+N-1)%N; }
        private int DER(int i){ return (i+1)%N; }

        private void loop(int i){
            Random rnd=new Random();
            try{
                while(running){
                    pensar(i, 400+rnd.nextInt(600));
                    tomar(i);
                    comer(i, 500+rnd.nextInt(700));
                    soltar(i);
                }
            }catch(InterruptedException ignored){}
        }
        private void pensar(int i,int ms) throws InterruptedException { setEstado(i, Estado.PENSANDO); Thread.sleep(ms); }
        private void comer(int i,int ms) throws InterruptedException {
            setEstado(i, Estado.COMIENDO);
            setTenedor(i, true);
            setTenedor(IZQ(i), true);
            Thread.sleep(ms);
        }
        private void setEstado(int i, Estado e){
            lock.lock(); try { state[i]=e; } finally { lock.unlock(); }
            SwingUtilities.invokeLater(() -> view.setEstado(i,e));
        }
        private void setTenedor(int t, boolean uso){
            SwingUtilities.invokeLater(() -> view.setTenedor(t, uso));
        }
        private void tomar(int i) throws InterruptedException {
            lock.lock();
            try{
                state[i]=Estado.HAMBRIENTO;
                SwingUtilities.invokeLater(() -> view.setEstado(i, Estado.HAMBRIENTO));
                test(i);
                while(state[i]!=Estado.COMIENDO) self[i].await();
            } finally { lock.unlock(); }
        }
        private void soltar(int i){
            lock.lock();
            try{
                state[i]=Estado.PENSANDO;
                SwingUtilities.invokeLater(() -> {
                    view.setEstado(i, Estado.PENSANDO);
                    view.setTenedor(i,false);
                    view.setTenedor(IZQ(i),false);
                });
                test(IZQ(i)); test(DER(i));
            } finally { lock.unlock(); }
        }
        private void test(int i){
            if(state[i]==Estado.HAMBRIENTO &&
               state[IZQ(i)]!=Estado.COMIENDO &&
               state[DER(i)]!=Estado.COMIENDO){
                state[i]=Estado.COMIENDO;
                self[i].signal();
            }
        }
        void start(){ if(running) return; running=true; for(Thread t: th) if(!t.isAlive()) t.start(); }
        void stop(){ running=false; for(Thread t: th) t.interrupt(); }
    }
    
    // ======== CLASES PARA DEADLOCK ========
    // Panel visual para mostrar el deadlock
    static class DiningPanelDeadlock extends JPanel {
        private final int N;
        private final EstadoDeadlock[] estado;
        private final boolean[] tenedor;
        private long animTime = 0;

        DiningPanelDeadlock(int n){
            this.N=n;
            this.estado=new EstadoDeadlock[N]; 
            Arrays.fill(estado, EstadoDeadlock.PENSANDO);
            this.tenedor=new boolean[N];
            setOpaque(true);
            setBackground(new Color(115,115,115));
            
            // Timer para animación de deadlock (todos pulsando)
            new javax.swing.Timer(50, e -> {
                animTime = System.currentTimeMillis();
                repaint();
            }).start();
        }
        
        void setEstado(int i, EstadoDeadlock e){ estado[i]=e; repaint(); }
        void setTenedor(int i, boolean enUso){ tenedor[i]=enUso; repaint(); }

        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w=getWidth(), h=getHeight();
            int cx=w/2, cy=h/2, r=Math.min(w,h)/3;

            // Mesa con tono rojizo para indicar deadlock
            g2.setColor(new Color(80,0,0,60));
            g2.fillOval(cx-r-27, cy-r-27, 2*(r+30), 2*(r+30));
            g2.setColor(new Color(80,40,40));
            g2.fillOval(cx-r-30, cy-r-30, 2*(r+30), 2*(r+30));

            // Tenedores
            for(int i=0;i<N;i++){
                double a=2*Math.PI*i/N - Math.PI/2 + Math.PI/N;
                int x1=(int)(cx+(r-18)*Math.cos(a));
                int y1=(int)(cy+(r-18)*Math.sin(a));
                int x2=(int)(cx+(r+18)*Math.cos(a));
                int y2=(int)(cy+(r+18)*Math.sin(a));
                
                if(tenedor[i]) { 
                    g2.setColor(new Color(250, 100, 100));
                    g2.setStroke(new BasicStroke(6));
                } else { 
                    g2.setColor(new Color(180,180,180)); 
                    g2.setStroke(new BasicStroke(3)); 
                }
                g2.drawLine(x1,y1,x2,y2);
            }

            // Filósofos - todos pulsando en HAMBRIENTO (deadlock)
            for(int i=0;i<N;i++){
                double a=2*Math.PI*i/N - Math.PI/2;
                int x=(int)(cx+r*Math.cos(a));
                int y=(int)(cy+r*Math.sin(a));
                
                Color c;
                int size = 52;
                
                if(estado[i] == EstadoDeadlock.HAMBRIENTO){
                    // Todos pulsando simultáneamente (indicador de deadlock)
                    float pulse = (float)(1.0f + 0.15f * Math.sin(animTime / 150.0));
                    size = (int)(52 * pulse);
                    c = new Color(255, 100, 0); // Naranja intenso
                    
                    // Efecto de advertencia
                    g2.setColor(new Color(255, 100, 0, 30));
                    g2.fillOval(x-40,y-40,80,80);
                } else {
                    c = new Color(200,200,200);
                }
                
                // Sombra
                g2.setColor(new Color(0,0,0,40));
                g2.fillOval(x-size/2+2,y-size/2+2,size,size);
                // Filósofo
                g2.setColor(c);
                g2.fillOval(x-size/2,y-size/2,size,size);
                // Borde
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(x-size/2,y-size/2,size,size);
                // Etiqueta
                g2.setFont(new Font("Arial", Font.BOLD, 16));
                FontMetrics fm=g2.getFontMetrics();
                String lbl="F"+i;
                g2.setColor(Color.WHITE);
                g2.drawString(lbl, x-fm.stringWidth(lbl)/2, y+6);
            }
            
            // Advertencia de deadlock
            g2.setFont(new Font("Arial", Font.BOLD, 20));
            g2.setColor(new Color(255, 50, 50));
            String warning = "⚠ DEADLOCK ⚠";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(warning, cx - fm.stringWidth(warning)/2, 30);
        }
    }
    
    // Simulación que INTENCIONALMENTE crea deadlock
    static class DiningSimDeadlock {
        private final int N=5;
        private final DiningPanelDeadlock view;
        private final GrafoFilosofosDeadlock grafo;
        private final EstadoDeadlock[] state = new EstadoDeadlock[N];
        private final ReentrantLock[] tenedores = new ReentrantLock[N];
        private final Thread[] th = new Thread[N];
        private volatile boolean running=false;

        DiningSimDeadlock(DiningPanelDeadlock view, GrafoFilosofosDeadlock grafo){
            this.view=view;
            this.grafo=grafo;
            Arrays.fill(state, EstadoDeadlock.PENSANDO);
            for(int i=0;i<N;i++){
                tenedores[i] = new ReentrantLock();
                final int id=i;
                th[i]=new Thread(() -> loop(id), "Filosofo-Deadlock-"+id);
            }
        }

        private void loop(int i){
            Random rnd=new Random();
            try{
                while(running){
                    // Pensar
                    setEstado(i, EstadoDeadlock.PENSANDO);
                    Thread.sleep(800 + rnd.nextInt(400));
                    
                    // DEADLOCK: Todos toman PRIMERO el tenedor izquierdo
                    setEstado(i, EstadoDeadlock.HAMBRIENTO);
                    
                    // Tomar tenedor izquierdo (mismo para todos = circular wait)
                    tenedores[i].lock();
                    setTenedor(i, true);
                    
                    // Pequeña pausa para que todos tomen su tenedor izquierdo
                    Thread.sleep(100);
                    
                    // Intentar tomar tenedor derecho (AQUÍ OCURRE EL DEADLOCK)
                    // F0 espera tenedor 1, F1 espera tenedor 2, ..., F4 espera tenedor 0
                    int derecho = (i+1) % N;
                    tenedores[derecho].lock(); // BLOQUEO ETERNO
                    
                    // Nunca llegarán aquí
                    setTenedor(derecho, true);
                    Thread.sleep(1000);
                    
                    tenedores[derecho].unlock();
                    tenedores[i].unlock();
                    setTenedor(i, false);
                    setTenedor(derecho, false);
                }
            }catch(InterruptedException ignored){
                // Liberar recursos si es interrumpido
                if(tenedores[i].isHeldByCurrentThread()) tenedores[i].unlock();
                int derecho = (i+1) % N;
                if(tenedores[derecho].isHeldByCurrentThread()) tenedores[derecho].unlock();
            }
        }
        
        private void setEstado(int i, EstadoDeadlock e){
            state[i]=e;
            SwingUtilities.invokeLater(() -> {
                view.setEstado(i,e);
                grafo.setEstado(i, e);
            });
        }
        
        private void setTenedor(int t, boolean uso){
            SwingUtilities.invokeLater(() -> view.setTenedor(t, uso));
        }
        
        EstadoDeadlock getEstado(int i){ return state[i]; }
        void start(){ if(running) return; running=true; for(Thread t: th) if(!t.isAlive()) t.start(); }
        void stop(){ running=false; for(Thread t: th) t.interrupt(); }
    }
    
    // Grafo visual para mostrar el deadlock
    class GrafoFilosofosDeadlock extends GrafoPanel {
        private final EstadoDeadlock[] estados = new EstadoDeadlock[5];
        
        GrafoFilosofosDeadlock(){
            Arrays.fill(estados, EstadoDeadlock.PENSANDO);
        }
        
        void setEstado(int i, EstadoDeadlock e){ 
            estados[i]=e; 
            repaint();
        }
        
        @Override
        protected void dibujar(Graphics2D g2, int w, int h){
            int cx=w/2, cy=h/2, r=Math.min(w,h)/3;
            
            // Título con advertencia
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.setColor(new Color(255,50,50));
            String titulo="GRAFO - DEADLOCK CIRCULAR";
            FontMetrics fm=g2.getFontMetrics();
            g2.drawString(titulo, cx-fm.stringWidth(titulo)/2, 25);
            
            // Aristas circulares (espera circular)
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for(int i=0; i<5; i++){
                double a1 = 2*Math.PI*i/5 - Math.PI/2;
                double a2 = 2*Math.PI*((i+1)%5)/5 - Math.PI/2;
                int x1=(int)(cx+r*Math.cos(a1));
                int y1=(int)(cy+r*Math.sin(a1));
                int x2=(int)(cx+r*Math.cos(a2));
                int y2=(int)(cy+r*Math.sin(a2));
                
                // Flecha roja indicando espera
                g2.setColor(new Color(200,50,50,150));
                drawArrow(g2, x1, y1, x2, y2);
            }
            
            // Nodos (filósofos)
            for(int i=0; i<5; i++){
                double a = 2*Math.PI*i/5 - Math.PI/2;
                int x=(int)(cx+r*Math.cos(a));
                int y=(int)(cy+r*Math.sin(a));
                
                Color c;
                if(estados[i] == EstadoDeadlock.HAMBRIENTO){
                    // Naranja pulsante para deadlock
                    float pulse = (float)(0.7f + 0.3f * Math.sin(System.currentTimeMillis() / 150.0 + i));
                    c = new Color(255, (int)(120*pulse), 0);
                } else {
                    c = new Color(200,200,200);
                }
                
                // Sombra
                g2.setColor(new Color(0,0,0,30));
                g2.fillOval(x-22, y-22, 44, 44);
                // Nodo
                g2.setColor(c);
                g2.fillOval(x-20, y-20, 40, 40);
                // Borde
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(x-20, y-20, 40, 40);
                // Etiqueta
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                fm=g2.getFontMetrics();
                String lbl="F"+i;
                g2.setColor(Color.WHITE);
                g2.drawString(lbl, x-fm.stringWidth(lbl)/2, y+5);
            }
            
            // Leyenda
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            g2.setColor(new Color(255,120,0));
            g2.fillOval(10, h-45, 15, 15);
            g2.setColor(Color.WHITE);
            g2.drawString("Bloqueado (Hambriento)", 30, h-33);
            
            g2.setColor(new Color(200,200,200));
            g2.fillOval(10, h-25, 15, 15);
            g2.setColor(Color.WHITE);
            g2.drawString("Pensando", 30, h-13);
        }
        
        private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2){
            // Línea principal
            g2.drawLine(x1, y1, x2, y2);
            
            // Punta de flecha
            double angle = Math.atan2(y2-y1, x2-x1);
            int arrowSize = 10;
            int x3 = (int)(x2 - arrowSize*Math.cos(angle-Math.PI/6));
            int y3 = (int)(y2 - arrowSize*Math.sin(angle-Math.PI/6));
            int x4 = (int)(x2 - arrowSize*Math.cos(angle+Math.PI/6));
            int y4 = (int)(y2 - arrowSize*Math.sin(angle+Math.PI/6));
            g2.fillPolygon(new int[]{x2,x3,x4}, new int[]{y2,y3,y4}, 3);
        }
    }
    
    // ======== SUPERCOMPUTADOR COMPARTIDO ========
    static class SupercomputadorPanel extends JPanel {
        volatile double nodosDisponibles = 5;
        volatile double memoriaDisponible = 10;
        volatile double canalesDisponibles = 3;
        volatile int investigadoresActivos = 0;
        private volatile boolean[] investigadorActivo = new boolean[5];
        private long animTime = 0;
        
        SupercomputadorPanel(){
            setOpaque(true);
            setBackground(new Color(115,115,115));
            new javax.swing.Timer(50, e -> {
                animTime = System.currentTimeMillis();
                repaint();
            }).start();
        }
        
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int w=getWidth(), h=getHeight();
            
            // Título
            g2.setColor(new Color(100, 150, 255));
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            g2.drawString("Supercomputador Compartido", 20, 30);
            
            // Panel central del supercomputador - llena el espacio disponible
            int panelX = 20;
            int panelY = 48;
            int panelWidth = 390;
            int panelHeight = 355;
            
            g2.setColor(new Color(60, 60, 80));
            g2.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 15, 15);
            g2.setColor(new Color(100, 150, 255));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 15, 15);
            
            // Recursos disponibles - centrado
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            FontMetrics fmTitle = g2.getFontMetrics();
            String tituloRecursos = "RECURSOS DISPONIBLES";
            int titleX = panelX + (panelWidth - fmTitle.stringWidth(tituloRecursos)) / 2;
            g2.drawString(tituloRecursos, titleX, 65);
            
            // Centrar las 3 cajas de recursos - más grandes
            int boxWidth = 105;
            int boxHeight = 38;
            int spacing = 3;
            int totalWidthRecursos = boxWidth * 3 + spacing * 2;
            int startX = panelX + (panelWidth - totalWidthRecursos) / 2;
            
            // Nodos
            g2.setColor(new Color(100, 200, 120));
            g2.fillRoundRect(startX, 75, boxWidth, boxHeight, 6, 6);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(startX, 75, boxWidth, boxHeight, 6, 6);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            g2.drawString("Nodos: " + (int)nodosDisponibles + "/5", startX + 6, 96);
            
            // Memoria
            g2.setColor(new Color(100, 150, 255));
            g2.fillRoundRect(startX + boxWidth + spacing, 75, boxWidth, boxHeight, 6, 6);
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(startX + boxWidth + spacing, 75, boxWidth, boxHeight, 6, 6);
            g2.setColor(Color.WHITE);
            g2.drawString("Mem: " + (int)memoriaDisponible + "/10", startX + boxWidth + spacing + 4, 96);
            
            // Canales
            g2.setColor(new Color(255, 200, 100));
            g2.fillRoundRect(startX + (boxWidth + spacing) * 2, 75, boxWidth, boxHeight, 6, 6);
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(startX + (boxWidth + spacing) * 2, 75, boxWidth, boxHeight, 6, 6);
            g2.setColor(Color.WHITE);
            g2.drawString("Canal: " + (int)canalesDisponibles + "/3", startX + (boxWidth + spacing) * 2 + 8, 96);
            
            // Investigadores activos - centrado, con mucho más espacio
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            String textoInv = "Investigadores: " + investigadoresActivos;
            FontMetrics fmInv = g2.getFontMetrics();
            int invX = panelX + (panelWidth - fmInv.stringWidth(textoInv)) / 2;
            g2.drawString(textoInv, invX, 142);
            
            // Barra de investigadores - 3 arriba, 2 abajo, más grande y con espacio
            int invBoxWidth = 90;
            int invBoxHeight = 50;
            int invSpacingH = 3;
            int invSpacingV = 8;
            
            // Primera fila: 3 investigadores (I0, I1, I2)
            int totalWidthInv3 = invBoxWidth * 3 + invSpacingH * 2;
            int startInvX3 = panelX + (panelWidth - totalWidthInv3) / 2;
            
            for(int i=0; i<3; i++){
                int x = startInvX3 + i * (invBoxWidth + invSpacingH);
                int y = 158;
                renderInvestigador(g2, i, x, y, invBoxWidth, invBoxHeight);
            }
            
            // Segunda fila: 2 investigadores (I3, I4) - centrados
            int totalWidthInv2 = invBoxWidth * 2 + invSpacingH;
            int startInvX2 = panelX + (panelWidth - totalWidthInv2) / 2;
            
            for(int i=3; i<5; i++){
                int x = startInvX2 + (i-3) * (invBoxWidth + invSpacingH);
                int y = 215 + invSpacingV;
                renderInvestigador(g2, i, x, y, invBoxWidth, invBoxHeight);
            }
        }
        
        private void renderInvestigador(Graphics2D g2, int i, int x, int y, int width, int height){
            if(investigadorActivo[i]){
                float pulse = (float)(0.7f + 0.3f * Math.sin(animTime / 150.0 + i));
                Color c = new Color(255, (int)(150*pulse), 0);
                g2.setColor(c);
            } else {
                g2.setColor(new Color(140, 140, 140));
            }
            
            g2.fillRoundRect(x, y, width, height, 4, 4);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, width, height, 4, 4);
            
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.drawString("I" + i, x + 33, y + 29);
            
            // Indicador de prioridad
            g2.setFont(new Font("Arial", Font.PLAIN, 7));
            boolean esUrgente = (i == 0 || i == 2);
            String prioridad = esUrgente ? "URGENTE" : "Normal";
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(prioridad);
            g2.drawString(prioridad, x + (width - textWidth) / 2, y + 43);
        }
    }
    
    static class SupercomputadorSim {
        private final int N = 5;
        private final SupercomputadorPanel view;
        private final GrafoSupercomputador grafo;
        
        // Monitor según pseudocódigo
        private int nodos = 5;
        private int memoria = 10;
        private int canales = 3;
        
        // Colas de prioridad
        private final java.util.Queue<Thread> colaAlta = new java.util.LinkedList<>();
        private final java.util.Queue<Thread> colaNormal = new java.util.LinkedList<>();
        private final ReentrantLock lock = new ReentrantLock(true);
        private final Condition esperar = lock.newCondition();
        
        // Anti-inanición: contador de urgentes atendidos consecutivamente
        private int urgentesConsecutivos = 0;
        private final int MAX_URGENTES_CONSECUTIVOS = 3; // Después de 3 urgentes, dar paso a 1 normal
        
        private final Thread[] investigadores = new Thread[N];
        private volatile boolean running = false;
        private final boolean[] urgente = {true, false, true, false, false}; // Proyectos urgentes
        
        SupercomputadorSim(SupercomputadorPanel view, GrafoSupercomputador grafo){
            this.view = view;
            this.grafo = grafo;
            
            for(int i=0; i<N; i++){
                final int id = i;
                investigadores[i] = new Thread(() -> cicloInvestigador(id), "Inv-"+id);
            }
        }
        
        // Función del pseudocódigo: boolean recursosDisponibles()
        private boolean recursosDisponibles(){
            return nodos > 0 && memoria > 0 && canales > 0;
        }
        
        // Función del pseudocódigo: void solicitarAcceso(boolean urgente)
        private void solicitarAcceso(boolean urgente) throws InterruptedException {
            lock.lock();
            try {
                Thread currentThread = Thread.currentThread();
                
                if (urgente) {
                    colaAlta.add(currentThread);
                } else {
                    colaNormal.add(currentThread);
                }
                
                while (true) {
                    // Verificar si soy elegible con mecanismo anti-inanición
                    boolean soyElegible = false;
                    
                    // Si soy urgente y estoy al frente de la cola urgente
                    if (urgente && !colaAlta.isEmpty() && colaAlta.peek() == currentThread) {
                        // Verificar límite de urgentes consecutivos
                        if (colaNormal.isEmpty() || urgentesConsecutivos < MAX_URGENTES_CONSECUTIVOS) {
                            soyElegible = true;
                        }
                    } 
                    // Si soy normal, al frente de mi cola, y no hay urgentes (o ya pasaron suficientes urgentes)
                    else if (!urgente && !colaNormal.isEmpty() && colaNormal.peek() == currentThread) {
                        if (colaAlta.isEmpty() || urgentesConsecutivos >= MAX_URGENTES_CONSECUTIVOS) {
                            soyElegible = true;
                        }
                    }
                    
                    if (soyElegible && recursosDisponibles()) {
                        // Asignar recursos
                        nodos--;
                        memoria--;
                        canales--;
                        
                        // Actualizar contador anti-inanición
                        if (urgente) {
                            urgentesConsecutivos++;
                        } else {
                            urgentesConsecutivos = 0; // Resetear cuando pasa un normal
                        }
                        
                        // Remover de la cola
                        if (urgente) {
                            colaAlta.remove();
                        } else {
                            colaNormal.remove();
                        }
                        
                        return; // Salir del método
                    }
                    
                    // Esperar
                    esperar.await();
                }
            } finally {
                lock.unlock();
            }
        }
        
        // Función del pseudocódigo: void liberarAcceso()
        private void liberarAcceso() {
            lock.lock();
            try {
                nodos++;
                memoria++;
                canales++;
                esperar.signalAll();
            } finally {
                lock.unlock();
            }
        }
        
        // Ciclo de cada investigador según pseudocódigo
        private void cicloInvestigador(int id){
            Random rnd = new Random();
            try{
                while(running){
                    // preparar_datos(id)
                    Thread.sleep(500 + rnd.nextInt(500));
                    
                    // supercomputador.solicitarAcceso(urgente)
                    solicitarAcceso(urgente[id]);
                    
                    view.investigadorActivo[id] = true;
                    view.investigadoresActivos++;
                    updateView();
                    
                    // ejecutar_simulacion(id)
                    Thread.sleep(1000 + rnd.nextInt(1000));
                    
                    // supercomputador.liberarAcceso()
                    liberarAcceso();
                    
                    view.investigadorActivo[id] = false;
                    view.investigadoresActivos--;
                    updateView();
                    
                    // analizar_resultados(id)
                    Thread.sleep(300 + rnd.nextInt(300));
                }
            }catch(InterruptedException ignored){}
        }
        
        private void updateView(){
            view.nodosDisponibles = nodos;
            view.memoriaDisponible = memoria;
            view.canalesDisponibles = canales;
            SwingUtilities.invokeLater(() -> view.repaint());
        }
        
        void start(){ if(running) return; running=true; for(Thread t: investigadores) if(!t.isAlive()) t.start(); }
        void stop(){ running=false; for(Thread t: investigadores) t.interrupt(); }
    }
    
    class GrafoSupercomputador extends GrafoPanel {
        private SupercomputadorPanel panel;
        
        void setPanel(SupercomputadorPanel p) { this.panel = p; }
        
        @Override
        void dibujar(Graphics2D g2, int width, int height){
            int cx = width/2, cy = height/2;
            
            // Título
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Grafo: Acceso a Recursos del Supercomputador", 20, 30);
            
            // Nodo central (Supercomputador)
            g2.setColor(new Color(100, 150, 255));
            g2.fillOval(cx-50, cy-50, 100, 100);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(cx-50, cy-50, 100, 100);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            g2.drawString("SUPERCOMP", cx-38, cy+8);
            
            // Recursos alrededor
            String[] recursos = {"Nodos\nC", "Memoria\nM", "Canales\nR"};
            Color[] colores = {new Color(100,200,120), new Color(100,150,255), new Color(255,200,100)};
            
            for(int i=0; i<3; i++){
                double angle = 2*Math.PI*i/3 - Math.PI/2;
                int rx = (int)(cx + 120 * Math.cos(angle));
                int ry = (int)(cy + 120 * Math.sin(angle));
                
                // Nodo recurso
                g2.setColor(colores[i]);
                g2.fillOval(rx-25, ry-25, 50, 50);
                g2.setColor(Color.BLACK);
                g2.drawOval(rx-25, ry-25, 50, 50);
                
                // Línea al centro
                g2.setColor(new Color(200,200,200));
                g2.setStroke(new BasicStroke(2));
                g2.drawLine(cx, cy, rx, ry);
                
                // Texto
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                String[] lines = recursos[i].split("\n");
                for(int j=0; j<lines.length; j++){
                    g2.drawString(lines[j], rx - fm.stringWidth(lines[j])/2, ry - 5 + j*10);
                }
            }
            
            // Investigadores (en círculo exterior)
            boolean[] activos = new boolean[5];
            if (panel != null) {
                for(int i=0; i<5; i++) {
                    activos[i] = panel.investigadorActivo[i];
                }
            }
            
            for(int i=0; i<5; i++){
                double angle = 2*Math.PI*i/5 - Math.PI/2;
                int ix = (int)(cx + 200 * Math.cos(angle));
                int iy = (int)(cy + 200 * Math.sin(angle));
                
                // Color según si está activo
                if(activos[i]){
                    float pulse = (float)(0.7f + 0.3f * Math.sin(System.currentTimeMillis() / 150.0 + i));
                    g2.setColor(new Color(255, (int)(150*pulse), 0));
                } else {
                    g2.setColor(new Color(200,200,200));
                }
                g2.fillOval(ix-15, iy-15, 30, 30);
                g2.setColor(Color.BLACK);
                g2.drawOval(ix-15, iy-15, 30, 30);
                
                // Línea al supercomputador (sólida si activo, punteada si no)
                if(activos[i]){
                    g2.setStroke(new BasicStroke(2));
                    g2.setColor(new Color(255, 150, 0));
                } else {
                    g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 
                        10.0f, new float[]{5}, 0.0f));
                    g2.setColor(new Color(150,150,150));
                }
                g2.drawLine(ix, iy, cx, cy);
                
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 10));
                g2.drawString("I"+i, ix-6, iy+5);
            }
        }
    }

    // ======== Barbero Dormilón ========
    private void cargarBarbero() {
        // Actualizar grafo
        GrafoBarbero grafo = new GrafoBarbero();
        grafoActual = grafo;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        JButton iniciar = new JButton("Iniciar");
        JButton detener = new JButton("Detener");
        top.add(iniciar); top.add(detener);
        cont.add(top, BorderLayout.NORTH);

        BarberPanel panel = new BarberPanel();
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        BarberSim sim = new BarberSim(panel, grafo);
        
        // ========== Gráficas Dinámicas para Barbero ==========
        DataSeries serieClientesEsperando = new DataSeries("Clientes esperando", new Color(255, 150, 100), 200);
        DataSeries serieBarberOcupado = new DataSeries("Barbero ocupado", new Color(100, 200, 120), 200);
        
        LineChartPanel graficaClientes = new LineChartPanel(serieClientesEsperando, "Clientes en espera");
        graficaClientes.setYRange(0, 5);
        
        LineChartPanel graficaBarbero = new LineChartPanel(serieBarberOcupado, "Estado del Barbero");
        graficaBarbero.setYRange(0, 1.2);
        
        ChartCarouselPanel carruselBarbero = new ChartCarouselPanel();
        carruselBarbero.agregarGrafica(graficaClientes);
        carruselBarbero.agregarGrafica(graficaBarbero);
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselBarbero, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();
        
        iniciar.addActionListener(e -> {
            carruselBarbero.limpiarGraficas();
            sim.start();
        });
        detener.addActionListener(e -> sim.stop());
        
        // Thread para actualizar gráficas del barbero
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    serieClientesEsperando.agregarPunto(panel.clientesEnSala);
                    serieBarberOcupado.agregarPunto(panel.barberoDurmiendo ? 0.0 : 1.0);
                } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    static class BarberPanel extends JPanel {
        private volatile boolean barberoDurmiendo = true;
        private volatile int clientesEnSala = 0;
        private volatile boolean clienteEnSilla = false;
        private final int CAPACIDAD_SALA = 4;
        private float sleepAnimation = 0;
        private float scissorsAnimation = 0;
        private long animTime = 0;

        BarberPanel() {
            setPreferredSize(new Dimension(300, 400));
            setOpaque(true);
            setBackground(new Color(115,115,115));
            
            // Timer para animación
            new javax.swing.Timer(50, e -> {
                animTime = System.currentTimeMillis();
                if (barberoDurmiendo) {
                    sleepAnimation = (float)Math.sin(animTime / 500.0) * 5;
                } else {
                    scissorsAnimation = (float)Math.sin(animTime / 150.0) * 10;
                }
                repaint();
            }).start();
        }

        void setBarberoDurmiendo(boolean durmiendo) { 
            this.barberoDurmiendo = durmiendo; 
            repaint(); 
        }
        
        void setClientesEnSala(int cantidad) { 
            this.clientesEnSala = cantidad; 
            repaint(); 
        }
        
        void setClienteEnSilla(boolean enSilla) { 
            this.clienteEnSilla = enSilla; 
            repaint(); 
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Barbero con animación
            int barberoY = 150 + (int)sleepAnimation;
            
            // Sombra del barbero
            g2.setColor(new Color(0,0,0,30));
            g2.fillRect(53, barberoY+3, 80, 120);
            
            // Cuerpo del barbero
            if (barberoDurmiendo) {
                // Barbero durmiendo - color gris pulsante
                float pulse = (float)(0.7f + 0.3f * Math.sin(animTime / 800.0));
                g2.setColor(new Color(150, 150, 150, (int)(200 * pulse)));
            } else {
                // Barbero trabajando - verde
                g2.setColor(new Color(80,200,120));
            }
            g2.fillRect(50, barberoY, 80, 120);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(50, barberoY, 80, 120);
            
            // Texto con emoji animado
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            if (barberoDurmiendo) {
                // Z's flotando
                g2.drawString("💤", 90, barberoY - 10 + (int)(Math.sin(animTime / 400.0) * 3));
                g2.setFont(new Font("Arial", Font.BOLD, 11));
                g2.drawString("Durmiendo", 50, barberoY - 15);
            } else {
                // Tijeras moviéndose
                int scissorX = 90 + (int)scissorsAnimation;
                g2.drawString("✂️", scissorX, barberoY - 10);
                g2.setFont(new Font("Arial", Font.BOLD, 11));
                g2.drawString("Cortando", 55, barberoY - 15);
            }

            // Silla de barbero
            g2.setColor(clienteEnSilla ? new Color(255,100,100) : new Color(200,200,200));
            g2.fillRect(160, 200, 60, 80);
            g2.setColor(Color.BLACK);
            g2.drawRect(160, 200, 60, 80);
            g2.drawString("Silla", 165, 195);

            // Sala de espera
            g2.setColor(new Color(180,180,180));
            g2.fillRect(240, 150, 120, 120);
            g2.setColor(Color.BLACK);
            g2.drawRect(240, 150, 120, 120);
            g2.drawString("Sala Espera: " + clientesEnSala + "/" + CAPACIDAD_SALA, 245, 140);

            // Sillas de espera
            int sillasOcupadas = Math.min(clientesEnSala, CAPACIDAD_SALA);
            for (int i = 0; i < CAPACIDAD_SALA; i++) {
                g2.setColor(i < sillasOcupadas ? new Color(255,165,0) : new Color(220,220,220));
                g2.fillRect(250 + (i * 25), 160, 20, 30);
                g2.setColor(Color.BLACK);
                g2.drawRect(250 + (i * 25), 160, 20, 30);
            }

            // Estado
            g2.setColor(Color.WHITE);
            g2.drawString("Barbero: " + (barberoDurmiendo ? "DURMIENDO" : "ACTIVO"), 50, 300);
            g2.drawString("Clientes en sala: " + clientesEnSala, 50, 320);
            g2.drawString("Silla ocupada: " + (clienteEnSilla ? "S�?" : "NO"), 50, 340);
        }
    }

    static class BarberSim {
        private final BarberPanel view;
        private final GrafoBarbero grafo;
        private final int CAPACIDAD_SALA = 4;
        private volatile int clientesEnSala = 0;
        private volatile boolean barberoDurmiendo = true;
        private volatile boolean clienteEnSilla = false;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition barberoCond = lock.newCondition();
        private final Condition clienteCond = lock.newCondition();
        private final Thread barberoThread;
        private final Thread clienteGenerator;
        private volatile boolean running = false;

        BarberSim(BarberPanel view, GrafoBarbero grafo) {
            this.view = view;
            this.grafo = grafo;
            
            barberoThread = new Thread(() -> {
                try {
                    while (true) {
                        lock.lock();
                        try {
                            while (clientesEnSala == 0) {
                                barberoDurmiendo = true;
                                updateView();
                                barberoCond.await();
                            }
                            barberoDurmiendo = false;
                            clienteEnSilla = true;
                            clientesEnSala--;
                            updateView();
                        } finally {
                            lock.unlock();
                        }

                        // Cortar pelo
                        @SuppressWarnings("BusyWait")
                        long sleepTime = 800 + (int)(Math.random() * 500);
                        Thread.sleep(sleepTime);
                        
                        lock.lock();
                        try {
                            clienteEnSilla = false;
                            clienteCond.signal();
                            updateView();
                        } finally {
                            lock.unlock();
                        }
                    }
                } catch (InterruptedException ignored) {}
            }, "Barbero");

            clienteGenerator = new Thread(() -> {
                try {
                    Random rnd = new Random();
                    while (true) {
                        @SuppressWarnings("BusyWait")
                        long sleepTime = 1000 + rnd.nextInt(2000); // Llega un cliente
                        Thread.sleep(sleepTime);
                        
                        if (running) {
                            lock.lock();
                            try {
                                if (clientesEnSala < CAPACIDAD_SALA) {
                                    clientesEnSala++;
                                    updateView();
                                    if (barberoDurmiendo) {
                                        barberoCond.signal();
                                    }
                                }
                            } finally {
                                lock.unlock();
                            }
                        }
                    }
                } catch (InterruptedException ignored) {}
            }, "ClienteGenerator");
        }

        private void updateView() {
            SwingUtilities.invokeLater(() -> {
                view.setBarberoDurmiendo(barberoDurmiendo);
                view.setClientesEnSala(clientesEnSala);
                view.setClienteEnSilla(clienteEnSilla);
                
                if (grafo != null) {
                    grafo.setBarberoDurmiendo(barberoDurmiendo);
                    grafo.setClientesEsperando(clientesEnSala);
                    grafo.setSillaOcupada(clienteEnSilla);
                }
            });
        }

        void start() {
            if (running) return;
            running = true;
            barberoThread.start();
            clienteGenerator.start();
        }

        void stop() {
            running = false;
            barberoThread.interrupt();
            clienteGenerator.interrupt();
        }
    }

    // ======== Fumadores ========
    private void cargarFumadores() {
        // Actualizar grafo
        GrafoFumadores grafo = new GrafoFumadores();
        grafoActual = grafo;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        JButton iniciar = new JButton("Iniciar");
        JButton detener = new JButton("Detener");
        top.add(iniciar); top.add(detener);
        cont.add(top, BorderLayout.NORTH);

        SmokersPanel panel = new SmokersPanel();
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        SmokersSim sim = new SmokersSim(panel, grafo);
        
        // ========== Gráficas Dinámicas para Fumadores ==========
        DataSeries[] seriesFumadores = new DataSeries[3];
        LineChartPanel[] graficasFumadores = new LineChartPanel[3];
        
        Color[] coloresFumadores = {
            new Color(255, 100, 100), new Color(100, 200, 255), new Color(100, 255, 100)
        };
        
        String[] nombresFumadores = {"Fumador 1", "Fumador 2", "Fumador 3"};
        
        for (int i = 0; i < 3; i++) {
            seriesFumadores[i] = new DataSeries(nombresFumadores[i], coloresFumadores[i], 200);
            graficasFumadores[i] = new LineChartPanel(seriesFumadores[i], nombresFumadores[i]);
            graficasFumadores[i].setYRange(0, 1.2);
        }
        
        ChartCarouselPanel carruselFumadores = new ChartCarouselPanel();
        for (int i = 0; i < 3; i++) {
            carruselFumadores.agregarGrafica(graficasFumadores[i]);
        }
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselFumadores, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();
        
        iniciar.addActionListener(e -> {
            carruselFumadores.limpiarGraficas();
            sim.start();
        });
        detener.addActionListener(e -> sim.stop());
        
        // Thread para actualizar gráficas de fumadores
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    for (int i = 0; i < 3; i++) {
                        seriesFumadores[i].agregarPunto(panel.fumadorActivo == i ? 1.0 : 0.0);
                    }
                } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    static class SmokersPanel extends JPanel {
        private final boolean[] tieneIngrediente = new boolean[3];
        private final String[] ingredientes = {"Tabaco", "Papel", "Fósforos"};
        private volatile boolean agenteActivo = false;
        private volatile String ingredientesEnMesa = "";
        private volatile int fumadorActivo = -1;

        SmokersPanel() {
            setPreferredSize(new Dimension(300, 400));
            setOpaque(true);
            setBackground(new Color(115,115,115));
        }

        void setTieneIngrediente(int fumador, boolean tiene) {
            tieneIngrediente[fumador] = tiene;
            repaint();
        }

        void setAgenteActivo(boolean activo) {
            agenteActivo = activo;
            repaint();
        }

        void setIngredientesEnMesa(String ingredientes) {
            ingredientesEnMesa = ingredientes;
            repaint();
        }

        void setFumadorActivo(int fumador) {
            fumadorActivo = fumador;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();

            // Agente
            g2.setColor(agenteActivo ? new Color(80,200,120) : new Color(150,150,150));
            g2.fillRect(w/2-40, 50, 80, 60);
            g2.setColor(Color.BLACK);
            g2.drawRect(w/2-40, 50, 80, 60);
            g2.drawString("Agente", w/2-20, 45);
            g2.drawString(agenteActivo ? "ACTIVO" : "ESPERANDO", w/2-30, 85);

            // Mesa
            g2.setColor(new Color(210,180,140));
            g2.fillRect(w/2-60, 130, 120, 40);
            g2.setColor(Color.BLACK);
            g2.drawRect(w/2-60, 130, 120, 40);
            g2.drawString("Mesa: " + ingredientesEnMesa, w/2-50, 125);

            // Fumadores
            int[] fumadorX = {w/4-30, w/2-30, 3*w/4-30};
            for (int i = 0; i < 3; i++) {
                // Fumador
                Color fumadorColor = (fumadorActivo == i) ? new Color(255,100,100) : 
                                   tieneIngrediente[i] ? new Color(255,200,100) : new Color(200,200,200);
                g2.setColor(fumadorColor);
                g2.fillRect(fumadorX[i], 200, 60, 80);
                g2.setColor(Color.BLACK);
                g2.drawRect(fumadorX[i], 200, 60, 80);
                
                // Ingrediente que tiene
                g2.drawString("Fumador " + (i+1), fumadorX[i]+5, 195);
                g2.drawString("Tiene:", fumadorX[i]+5, 220);
                g2.drawString(ingredientes[i], fumadorX[i]+5, 240);
                
                // Ingredientes que necesita
                String necesita = String.join("+", 
                    ingredientes[(i+1)%3], ingredientes[(i+2)%3]);
                g2.drawString(necesita, fumadorX[i]+5, 280);
            }

            // Estado general
            g2.setColor(Color.WHITE);
            g2.drawString("Problema de los Fumadores - 3 fumadores, cada uno con un ingrediente diferente", 10, 320);
            g2.drawString("El agente pone 2 ingredientes en la mesa. El fumador que tiene el tercero puede fumar.", 10, 340);
        }
    }

    static class SmokersSim {
        @SuppressWarnings("unused")
        private final SmokersPanel view;
        private final GrafoFumadores grafo;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition[] fumadorCond = new Condition[3];
        private final Condition agenteCond = lock.newCondition();
        private final boolean[] ingredientesEnMesa = new boolean[3];
        private final Thread agenteThread;
        private final Thread[] fumadorThreads = new Thread[3];
        private volatile boolean running = false;

        SmokersSim(SmokersPanel view, GrafoFumadores grafo) {
            this.view = view;
            this.grafo = grafo;
            
            for (int i = 0; i < 3; i++) {
                fumadorCond[i] = lock.newCondition();
                final int id = i;
                fumadorThreads[i] = new Thread(() -> {
                    try {
                        while (true) {
                            lock.lock();
                            try {
                                // Espera hasta que estén los ingredientes que necesita
                                while (!puedeFumar(id)) {
                                    view.setTieneIngrediente(id, false);
                                    fumadorCond[id].await();
                                }
                                
                                view.setTieneIngrediente(id, true);
                                view.setFumadorActivo(id);
                                if (grafo != null) {
                                    grafo.setFumadorActivo(id);
                                }
                            } finally {
                                lock.unlock();
                            }

                            // Fumar
                            @SuppressWarnings("BusyWait")
                            long sleepTime = 1000 + (int)(Math.random() * 500);
                            Thread.sleep(sleepTime);
                            
                            lock.lock();
                            try {
                                view.setFumadorActivo(-1);
                                view.setTieneIngrediente(id, false);
                                if (grafo != null) {
                                    grafo.setFumadorActivo(-1);
                                }
                                // Notificar al agente
                                agenteCond.signal();
                            } finally {
                                lock.unlock();
                            }
                        }
                    } catch (InterruptedException ignored) {}
                }, "Fumador-" + (id+1));
            }

            agenteThread = new Thread(() -> {
                try {
                    Random rnd = new Random();
                    while (true) {
                        @SuppressWarnings("BusyWait")
                        long sleepTime = 500; // Tiempo entre colocaciones
                        Thread.sleep(sleepTime);
                        
                        if (running) {
                            lock.lock();
                            try {
                                view.setAgenteActivo(true);
                                
                                // Elegir dos ingredientes aleatorios para poner en la mesa
                                int falta = rnd.nextInt(3);
                                Arrays.fill(ingredientesEnMesa, false);
                                for (int i = 0; i < 3; i++) {
                                    if (i != falta) {
                                        ingredientesEnMesa[i] = true;
                                    }
                                }
                                
                                // Actualizar vista
                                List<String> ingredientes = new ArrayList<>();
                                for (int i = 0; i < 3; i++) {
                                    if (ingredientesEnMesa[i]) {
                                        ingredientes.add(view.ingredientes[i]);
                                    }
                                }
                                String ingredientesTexto = String.join(" + ", ingredientes);
                                view.setIngredientesEnMesa(ingredientesTexto);
                                if (grafo != null) {
                                    grafo.setIngredientesEnMesa(ingredientesTexto);
                                }
                                
                                // Notificar a todos los fumadores
                                for (int i = 0; i < 3; i++) {
                                    fumadorCond[i].signal();
                                }
                                
                                // Esperar a que un fumador termine
                                agenteCond.await();
                                view.setAgenteActivo(false);
                                view.setIngredientesEnMesa("");
                                if (grafo != null) {
                                    grafo.setIngredientesEnMesa("");
                                }
                                Arrays.fill(ingredientesEnMesa, false);
                                
                            } finally {
                                lock.unlock();
                            }
                        }
                    }
                } catch (InterruptedException ignored) {}
            }, "Agente");
        }

        private boolean puedeFumar(int fumadorId) {
            // El fumador puede fumar si los dos ingredientes que necesita están en la mesa
            int ingrediente1 = (fumadorId + 1) % 3;
            int ingrediente2 = (fumadorId + 2) % 3;
            return ingredientesEnMesa[ingrediente1] && ingredientesEnMesa[ingrediente2];
        }

        void start() {
            if (running) return;
            running = true;
            agenteThread.start();
            for (Thread t : fumadorThreads) {
                t.start();
            }
        }

        @SuppressWarnings("unused")
        void stop() {
            running = false;
            agenteThread.interrupt();
            for (Thread t : fumadorThreads) {
                t.interrupt();
            }
        }
    }

    // ======== Lectores-Escritores ========
    @SuppressWarnings("unused")
    private void cargarLectoresEscritores() {
        // Actualizar grafo
        GrafoLectoresEscritores grafo = new GrafoLectoresEscritores();
        grafoActual = grafo;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        JButton iniciar = new JButton("Iniciar");
        JButton detener = new JButton("Detener");
        top.add(iniciar); top.add(detener);
        cont.add(top, BorderLayout.NORTH);

        ReadersWritersPanel panel = new ReadersWritersPanel();
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        ReadersWritersSim sim = new ReadersWritersSim(panel, grafo);
        
        // ========== Gráficas Dinámicas para Lectores-Escritores ==========
        DataSeries serieLectoresActivos = new DataSeries("Lectores activos", new Color(100, 200, 120), 200);
        DataSeries serieEscritorActivo = new DataSeries("Escritor activo", new Color(255, 150, 100), 200);
        
        LineChartPanel graficaLectores = new LineChartPanel(serieLectoresActivos, "Lectores leyendo");
        graficaLectores.setYRange(0, 4);
        
        LineChartPanel graficaEscritor = new LineChartPanel(serieEscritorActivo, "Escritor escribiendo");
        graficaEscritor.setYRange(0, 1.2);
        
        ChartCarouselPanel carruselLectoresEscritores = new ChartCarouselPanel();
        carruselLectoresEscritores.agregarGrafica(graficaLectores);
        carruselLectoresEscritores.agregarGrafica(graficaEscritor);
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselLectoresEscritores, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();
        
        iniciar.addActionListener(e -> {
            carruselLectoresEscritores.limpiarGraficas();
            sim.start();
        });
        detener.addActionListener(e -> sim.stop());
        
        // Thread para actualizar gráficas de lectores-escritores
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    serieLectoresActivos.agregarPunto(panel.lectoresActivos);
                    serieEscritorActivo.agregarPunto(panel.escritorActivo ? 1.0 : 0.0);
                } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    static class ReadersWritersPanel extends JPanel {
        private volatile int lectoresActivos = 0;
        private volatile boolean escritorActivo = false;
        private volatile int lectoresEnEspera = 0;
        private volatile int escritoresEnEspera = 0;
        private volatile String contenidoRecurso = "Recurso compartido";

        ReadersWritersPanel() {
            setPreferredSize(new Dimension(300, 500));
            setOpaque(true);
            setBackground(new Color(115,115,115));
        }

        void setLectoresActivos(int cantidad) {
            lectoresActivos = cantidad;
            repaint();
        }

        void setEscritorActivo(boolean activo) {
            escritorActivo = activo;
            repaint();
        }

        void setLectoresEnEspera(int cantidad) {
            lectoresEnEspera = cantidad;
            repaint();
        }

        void setEscritoresEnEspera(int cantidad) {
            escritoresEnEspera = cantidad;
            repaint();
        }

        void setContenidoRecurso(String contenido) {
            contenidoRecurso = contenido;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();

            // Recurso compartido
            g2.setColor(escritorActivo ? new Color(255,100,100) : 
                       lectoresActivos > 0 ? new Color(100,200,255) : new Color(200,200,200));
            g2.fillRect(w/2-80, 50, 160, 80);
            g2.setColor(Color.BLACK);
            g2.drawRect(w/2-80, 50, 160, 80);
            g2.drawString("Recurso Compartido", w/2-50, 45);
            g2.drawString(contenidoRecurso, w/2-70, 75);
            g2.drawString("Estado: " + 
                (escritorActivo ? "ESCRITOR ACTIVO" : 
                 lectoresActivos > 0 ? lectoresActivos + " LECTOR(ES)" : "LIBRE"), 
                w/2-70, 95);

            // Lectores activos
            g2.setColor(new Color(100,200,255));
            g2.drawString("Leyendo:", 50, 150);
            for (int i = 0; i < lectoresActivos; i++) {
                g2.fillRect(50 + (i * 25), 160, 20, 30);
                g2.setColor(Color.BLACK);
                g2.drawRect(50 + (i * 25), 160, 20, 30);
                g2.setColor(new Color(100,200,255));
            }

            // Escritor activo
            g2.setColor(new Color(255,100,100));
            if (escritorActivo) {
                g2.fillRect(w/2-10, 160, 20, 30);
                g2.setColor(Color.BLACK);
                g2.drawRect(w/2-10, 160, 20, 30);
            }
            g2.drawString("Escribiendo", w/2-25, 155);

            // Colas de espera
            g2.setColor(Color.WHITE);
            g2.drawString("En espera - Lectores: " + lectoresEnEspera, 50, 220);
            g2.drawString("En espera - Escritores: " + escritoresEnEspera, 50, 240);

            // Reglas
            g2.drawString("Reglas:", 50, 280);
            g2.drawString("- Múltiples lectores pueden leer simultáneamente", 50, 300);
            g2.drawString("- Solo un escritor puede escribir (exclusivo)", 50, 320);
            g2.drawString("- Los escritores tienen prioridad (prevención de inanición)", 50, 340);

            // Estadísticas
            g2.drawString("Estadísticas:", 50, 380);
            g2.drawString("Lectores activos: " + lectoresActivos, 50, 400);
            g2.drawString("Escritor activo: " + (escritorActivo ? "S�?" : "NO"), 50, 420);
        }
    }

    static class ReadersWritersSim {
        private final ReadersWritersPanel view;
        private final GrafoLectoresEscritores grafo;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition okToRead = lock.newCondition();
        private final Condition okToWrite = lock.newCondition();
        private volatile int activeReaders = 0;
        private volatile int waitingReaders = 0;
        private volatile int waitingWriters = 0;
        private volatile boolean activeWriter = false;
        private volatile int versionRecurso = 0;
        
        private final Thread[] readerThreads;
        private final Thread[] writerThreads;
        private volatile boolean running = false;

        ReadersWritersSim(ReadersWritersPanel view, GrafoLectoresEscritores grafo) {
            this.view = view;
            this.grafo = grafo;
            
            readerThreads = new Thread[3];
            for (int i = 0; i < 3; i++) {
                final int id = i;
                readerThreads[i] = new Thread(() -> {
                    try {
                        Random rnd = new Random();
                        while (true) {
                            // Esperar antes de intentar leer
                            @SuppressWarnings("BusyWait")
                            long sleepTime1 = 1000 + rnd.nextInt(2000);
                            Thread.sleep(sleepTime1);
                            
                            if (running) {
                                startRead();
                                
                                // Leer
                                view.setContenidoRecurso("Recurso v" + versionRecurso + " - Leyendo L" + id);
                                @SuppressWarnings("BusyWait")
                                long sleepTime2 = 800 + rnd.nextInt(800);
                                Thread.sleep(sleepTime2);
                                
                                endRead();
                            }
                        }
                    } catch (InterruptedException ignored) {}
                }, "Lector-" + id);
            }

            writerThreads = new Thread[2];
            for (int i = 0; i < 2; i++) {
                final int id = i;
                writerThreads[i] = new Thread(() -> {
                    try {
                        Random rnd = new Random();
                        while (true) {
                            // Esperar antes de intentar escribir
                            @SuppressWarnings("BusyWait")
                            long sleepTime1 = 2000 + rnd.nextInt(3000);
                            Thread.sleep(sleepTime1);
                            
                            if (running) {
                                startWrite();
                                
                                // Escribir
                                versionRecurso++;
                                view.setContenidoRecurso("Recurso v" + versionRecurso + " - Escrito por E" + id);
                                @SuppressWarnings("BusyWait")
                                long sleepTime2 = 1200 + rnd.nextInt(1000);
                                Thread.sleep(sleepTime2);
                                
                                endWrite();
                            }
                        }
                    } catch (InterruptedException ignored) {}
                }, "Escritor-" + id);
            }
        }

        private void startRead() throws InterruptedException {
            lock.lock();
            try {
                waitingReaders++;
                updateView();
                while (activeWriter || waitingWriters > 0) {
                    okToRead.await();
                }
                waitingReaders--;
                activeReaders++;
                updateView();
            } finally {
                lock.unlock();
            }
        }

        private void endRead() {
            lock.lock();
            try {
                activeReaders--;
                updateView();
                if (activeReaders == 0 && waitingWriters > 0) {
                    okToWrite.signal();
                }
            } finally {
                lock.unlock();
            }
        }

        private void startWrite() throws InterruptedException {
            lock.lock();
            try {
                waitingWriters++;
                updateView();
                while (activeReaders > 0 || activeWriter) {
                    okToWrite.await();
                }
                waitingWriters--;
                activeWriter = true;
                updateView();
            } finally {
                lock.unlock();
            }
        }

        private void endWrite() {
            lock.lock();
            try {
                activeWriter = false;
                updateView();
                if (waitingWriters > 0) {
                    okToWrite.signal();
                } else {
                    okToRead.signalAll();
                }
            } finally {
                lock.unlock();
            }
        }

        private void updateView() {
            SwingUtilities.invokeLater(() -> {
                view.setLectoresActivos(activeReaders);
                view.setEscritorActivo(activeWriter);
                view.setLectoresEnEspera(waitingReaders);
                view.setEscritoresEnEspera(waitingWriters);
                
                if (grafo != null) {
                    grafo.setLectoresActivos(activeReaders);
                    grafo.setEscritorActivo(activeWriter);
                    grafo.setLectoresEsperando(waitingReaders);
                    grafo.setEscritoresEsperando(waitingWriters);
                }
            });
        }

        void start() {
            if (running) return;
            running = true;
            for (Thread t : readerThreads) {
                t.start();
            }
            for (Thread t : writerThreads) {
                t.start();
            }
        }

        void stop() {
            running = false;
            for (Thread t : readerThreads) {
                t.interrupt();
            }
            for (Thread t : writerThreads) {
                t.interrupt();
            }
        }
    }

    // ======== Lienzo: Nodos y Flechas (actualizado) ========
    class Nodo extends JComponent {
        String nombre;
        boolean esProceso;
        Point dragOffset;
        JPopupMenu menu;
        Map<Nodo, Flecha> conexiones = new HashMap<>(); // Conexiones del nodo

        @SuppressWarnings("unused")
        Nodo(String nombre, String cmd, int mod, boolean esProceso) {
            this.nombre = nombre;
            this.esProceso = esProceso;
            setBounds(100, 100, 60, 60);
            setOpaque(false);
            menu = new JPopupMenu();
            JMenuItem asignar = new JMenuItem("Asignación");
            JMenuItem solicitar = new JMenuItem("Solicitud");
            JMenuItem eliminar = new JMenuItem("Eliminar");
            JMenuItem salir = new JMenuItem("Salir");
            menu.add(asignar);
            menu.add(solicitar);
            menu.add(eliminar);
            menu.add(salir);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    dragOffset = e.getPoint();
                    if (e.isPopupTrigger()) menu.show(Nodo.this, e.getX(), e.getY());
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (e.isPopupTrigger()) menu.show(Nodo.this, e.getX(), e.getY());
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    Point p = getLocation();
                    p.translate(e.getX() - dragOffset.x, e.getY() - dragOffset.y);
                    setLocation(p);
                    panelDerecho.repaint();
                }
            });

            asignar.addActionListener(e -> {
                if (nodoSeleccionado != null && nodoSeleccionado != Nodo.this) {
                    if (!conexiones.containsKey(nodoSeleccionado)) {
                        Flecha flecha = new Flecha(nodoSeleccionado, Nodo.this, Color.MAGENTA);
                        conexiones.put(nodoSeleccionado, flecha);
                        flechas.add(flecha);
                        nodoSeleccionado.conexiones.put(Nodo.this, flecha);
                        nodoSeleccionado = null;
                        panelDerecho.repaint();
                    } else {
                        JOptionPane.showMessageDialog(null, "Ya existe una conexión entre estos nodos.");
                    }
                } else nodoSeleccionado = Nodo.this;
            });

            solicitar.addActionListener(e -> {
                if (nodoSeleccionado != null && nodoSeleccionado != Nodo.this) {
                    if (!conexiones.containsKey(nodoSeleccionado)) {
                        Flecha flecha = new Flecha(Nodo.this, nodoSeleccionado, Color.BLUE);
                        conexiones.put(nodoSeleccionado, flecha);
                        flechas.add(flecha);
                        nodoSeleccionado.conexiones.put(Nodo.this, flecha);
                        nodoSeleccionado = null;
                        panelDerecho.repaint();
                    } else {
                        JOptionPane.showMessageDialog(null, "Ya existe una conexión entre estos nodos.");
                    }
                } else nodoSeleccionado = Nodo.this;
            });

            eliminar.addActionListener(e -> {
                flechas.removeIf(f -> f.origen == Nodo.this || f.destino == Nodo.this);
                conexiones.forEach((nodo, flecha) -> nodo.conexiones.remove(Nodo.this));
                conexiones.clear();
                panelDerecho.remove(Nodo.this);
                nodos.remove(Nodo.this);
                panelDerecho.repaint();
            });

            salir.addActionListener(e -> nodoSeleccionado = null);
        }

        @SuppressWarnings("unused")
        void dibujar(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(Color.PINK);
            if (esProceso) g2.fillOval(getX(), getY(), getWidth(), getHeight());
            else {
                g2.setColor(Color.ORANGE);
                g2.fillRect(getX(), getY(), getWidth(), getHeight());
            }
            g2.setColor(Color.BLACK);
            g2.drawString(nombre, getX() + 15, getY() + 35);
        }
    }

    class Flecha {
        Nodo origen, destino;
        Color color;

        Flecha(Nodo o, Nodo d, Color c) {
            origen = o;
            destino = d;
            color = c;
        }

        @SuppressWarnings("unused")
        void dibujar(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2));
            Point p1 = new Point(origen.getX() + 30, origen.getY() + 30);
            Point p2 = new Point(destino.getX() + 30, destino.getY() + 30);
            double angle = Math.atan2(p2.y - p1.y, p2.x - p1.x);
            Point p1b = new Point((int) (p1.x + 30 * Math.cos(angle)), (int) (p1.y + 30 * Math.sin(angle)));
            Point p2b = new Point((int) (p2.x - 30 * Math.cos(angle)), (int) (p2.y - 30 * Math.sin(angle)));
            g2.drawLine(p1b.x, p1b.y, p2b.x, p2b.y);
            int len = 10;
            int x1 = (int) (p2b.x - len * Math.cos(angle - Math.PI / 6));
            int y1 = (int) (p2b.y - len * Math.sin(angle - Math.PI / 6));
            int x2 = (int) (p2b.x - len * Math.cos(angle + Math.PI / 6));
            int y2 = (int) (p2b.y - len * Math.sin(angle + Math.PI / 6));
            g2.drawLine(p2b.x, p2b.y, x1, y1);
            g2.drawLine(p2b.x, p2b.y, x2, y2);
        }
    }

    // ======== Métodos de Deadlock ========
    private void ejecutarDeadlock() {
        // Actualizar grafo con versión deadlock de filósofos
        GrafoFilosofosDeadlock grafo = new GrafoFilosofosDeadlock();
        grafoActual = grafo;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        top.setBackground(new Color(115,115,115));
        JLabel titulo = new JLabel("DEADLOCK: Filósofos (Sin solución)", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(new Color(255, 100, 100));
        top.add(titulo);
        cont.add(top, BorderLayout.NORTH);

        DiningPanelDeadlock panel = new DiningPanelDeadlock(5);
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        DiningSimDeadlock sim = new DiningSimDeadlock(panel, grafo);
        
        // Gráficas para deadlock
        DataSeries[] seriesFilosofos = new DataSeries[5];
        LineChartPanel[] graficasFilosofos = new LineChartPanel[5];
        
        Color[] coloresFilosofos = {
            new Color(255, 100, 100), new Color(200, 100, 255), new Color(255, 200, 100),
            new Color(255, 150, 150), new Color(200, 150, 255)
        };
        
        String[] nombresFilosofos = {"Filósofo 1 ⚠", "Filósofo 2 ⚠", "Filósofo 3 ⚠", "Filósofo 4 ⚠", "Filósofo 5 ⚠"};
        
        for (int i = 0; i < 5; i++) {
            seriesFilosofos[i] = new DataSeries(nombresFilosofos[i], coloresFilosofos[i], 200);
            graficasFilosofos[i] = new LineChartPanel(seriesFilosofos[i], "Filósofo " + (i+1) + " (BLOQUEADO)");
            graficasFilosofos[i].setYRange(0, 1.2);
        }
        
        ChartCarouselPanel carruselDeadlock = new ChartCarouselPanel();
        for (int i = 0; i < 5; i++) {
            carruselDeadlock.agregarGrafica(graficasFilosofos[i]);
        }
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselDeadlock, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();
        
        sim.start();
        
        // Thread para actualizar gráficas mostrando deadlock
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    for (int i = 0; i < 5; i++) {
                        // Todos quedarán en estado HAMBRIENTO (deadlock)
                        boolean hambriento = panel.estado[i] == EstadoDeadlock.HAMBRIENTO;
                        seriesFilosofos[i].agregarPunto(hambriento ? 1.0 : 0.0);
                    }
                } catch (InterruptedException ignored) {}
            }
        }).start();
    }
    
    private void editarDeadlock() {
        grafoActual = null;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JTextArea explicacion = new JTextArea();
        explicacion.setText(
            "EDITAR CONDICIONES DE DEADLOCK\n\n" +
            "Las 4 condiciones necesarias para que ocurra un deadlock son:\n\n" +
            "1. EXCLUSIÓN MUTUA:\n" +
            "   Los recursos no pueden ser compartidos simultáneamente.\n" +
            "   Ejemplo: Un tenedor solo puede ser usado por un filósofo a la vez.\n\n" +
            "2. RETENCIÓN Y ESPERA (Hold and Wait):\n" +
            "   Un proceso retiene recursos mientras espera por otros.\n" +
            "   Ejemplo: Filósofo toma tenedor izquierdo y espera el derecho.\n\n" +
            "3. NO APROPIACIÓN (No Preemption):\n" +
            "   Los recursos no pueden ser quitados forzosamente.\n" +
            "   Ejemplo: Filósofo no suelta su tenedor hasta terminar de comer.\n\n" +
            "4. ESPERA CIRCULAR:\n" +
            "   Existe una cadena circular de procesos esperando recursos.\n" +
            "   Ejemplo: F0→tenedor0, F1→tenedor1, ..., F4→tenedor0 (ciclo)\n\n" +
            "Para PREVENIR deadlock, debemos romper al menos UNA de estas condiciones."
        );
        explicacion.setEditable(false);
        explicacion.setFont(new Font("Courier New", Font.PLAIN, 13));
        explicacion.setBackground(new Color(245, 245, 245));
        explicacion.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        explicacion.setLineWrap(true);
        explicacion.setWrapStyleWord(true);
        
        JScrollPane scroll = new JScrollPane(explicacion);
        cont.add(scroll, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();
        
        panelGraficas.removeAll();
        panelGraficas.revalidate();
        panelGraficas.repaint();
    }
    
    private void resolverDeadlock() {
        // Cargar la versión normal de filósofos (con solución)
        cargarFilosofos();
        
        // Mostrar mensaje explicativo
        JOptionPane.showMessageDialog(
            this,
            "SOLUCIÓN AL DEADLOCK:\n\n" +
            "La solución implementada en 'Filósofos' rompe la ESPERA CIRCULAR:\n\n" +
            "• Orden de adquisición de recursos\n" +
            "• Los filósofos pares toman primero el tenedor izquierdo\n" +
            "• Los filósofos impares toman primero el tenedor derecho\n" +
            "• Esto previene el ciclo de espera circular\n\n" +
            "Otras soluciones posibles:\n" +
            "• Limitar el número de filósofos que pueden tomar tenedores\n" +
            "• Usar un mesero (árbitro centralizado)\n" +
            "• Detectar y resolver deadlocks cuando ocurren",
            "Solución implementada",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    // ======== PROBLEMA FINAL: Investigadores y Supercomputador ========
    private void ejecutarProblemaFinal() {
        // Actualizar grafo
        GrafoSupercomputador grafo = new GrafoSupercomputador();
        grafoActual = grafo;
        panelGrafos.repaint();
        
        JPanel cont = new JPanel(new BorderLayout());
        cont.setBackground(new Color(115,115,115));
        cont.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel();
        JButton iniciar = new JButton("Iniciar");
        JButton detener = new JButton("Detener");
        top.add(iniciar); top.add(detener);
        cont.add(top, BorderLayout.NORTH);

        SupercomputadorPanel panel = new SupercomputadorPanel();
        cont.add(panel, BorderLayout.CENTER);

        panelIzquierdo.removeAll();
        panelIzquierdo.add(cont, BorderLayout.CENTER);
        panelIzquierdo.revalidate();
        panelIzquierdo.repaint();

        grafo.setPanel(panel);
        SupercomputadorSim sim = new SupercomputadorSim(panel, grafo);
        
        // ========== Gráficas Dinámicas para Supercomputador ==========
        DataSeries serieNodosDisp = new DataSeries("Nodos disponibles", new Color(100, 200, 120), 200);
        DataSeries serieMemoriaDisp = new DataSeries("Memoria disponible", new Color(100, 150, 255), 200);
        DataSeries serieCanalesDisp = new DataSeries("Canales disponibles", new Color(255, 200, 100), 200);
        DataSeries serieInvestigadores = new DataSeries("Investigadores trabajando", new Color(200, 100, 200), 200);
        
        LineChartPanel graficaNodos = new LineChartPanel(serieNodosDisp, "Nodos de Cómputo");
        graficaNodos.setYRange(0, 5);
        
        LineChartPanel graficaMemoria = new LineChartPanel(serieMemoriaDisp, "Memoria Compartida");
        graficaMemoria.setYRange(0, 10);
        
        LineChartPanel graficaCanales = new LineChartPanel(serieCanalesDisp, "Canales de Red");
        graficaCanales.setYRange(0, 3.5);
        
        LineChartPanel graficaInv = new LineChartPanel(serieInvestigadores, "Investigadores Activos");
        graficaInv.setYRange(0, 6);
        
        ChartCarouselPanel carruselSupercomp = new ChartCarouselPanel();
        carruselSupercomp.agregarGrafica(graficaNodos);
        carruselSupercomp.agregarGrafica(graficaMemoria);
        carruselSupercomp.agregarGrafica(graficaCanales);
        carruselSupercomp.agregarGrafica(graficaInv);
        
        panelGraficas.removeAll();
        panelGraficas.add(carruselSupercomp, BorderLayout.CENTER);
        panelGraficas.revalidate();
        panelGraficas.repaint();
        
        iniciar.addActionListener(e -> {
            carruselSupercomp.limpiarGraficas();
            sim.start();
        });
        detener.addActionListener(e -> sim.stop());
        
        // Thread para actualizar gráficas del supercomputador
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                    serieNodosDisp.agregarPunto(panel.nodosDisponibles);
                    serieMemoriaDisp.agregarPunto(panel.memoriaDisponible);
                    serieCanalesDisp.agregarPunto(panel.canalesDisponibles);
                    serieInvestigadores.agregarPunto(panel.investigadoresActivos);
                } catch (InterruptedException ignored) {}
            }
        }).start();
    }
    
    private void editarProblemaFinal() {
        JTextArea area = new JTextArea(28, 65);
        area.setText("PSEUDOCÓDIGO DEL MONITOR - SUPERCOMPUTADOR COMPARTIDO\n\n" +
            "monitor SuperComputador {\n" +
            "    int nodos = C;\n" +
            "    int memoria = M;\n" +
            "    int canales = R;\n" +
            "    Queue<Investigador> colaAlta = new Queue<>();\n" +
            "    Queue<Investigador> colaNormal = new Queue<>();\n" +
            "    Condition esperar = new Condition();\n" +
            "    \n" +
            "    boolean recursosDisponibles() {\n" +
            "        return nodos > 0 && memoria > 0 && canales > 0;\n" +
            "    }\n" +
            "    \n" +
            "    void solicitarAcceso(boolean urgente) {\n" +
            "        if (urgente) colaAlta.add(currentThread());\n" +
            "        else colaNormal.add(currentThread());\n" +
            "        \n" +
            "        while (true) {\n" +
            "            boolean soyElegible =\n" +
            "                (urgente && colaAlta.peek() == currentThread()) ||\n" +
            "                (!urgente && colaAlta.isEmpty() && colaNormal.peek() == currentThread());\n" +
            "            \n" +
            "            if (soyElegible && recursosDisponibles()) {\n" +
            "                nodos--;\n" +
            "                memoria--;\n" +
            "                canales--;\n" +
            "                if (urgente) colaAlta.remove(); else colaNormal.remove();\n" +
            "                return;\n" +
            "            }\n" +
            "            esperar.await();\n" +
            "        }\n" +
            "    }\n" +
            "    \n" +
            "    void liberarAcceso() {\n" +
            "        nodos++;\n" +
            "        memoria++;\n" +
            "        canales++;\n" +
            "        esperar.signalAll();\n" +
            "    }\n" +
            "}\n\n" +
            "// Ciclo de cada investigador\n" +
            "void investigador(int id, boolean urgente) {\n" +
            "    while (true) {\n" +
            "        preparar_datos(id);\n" +
            "        supercomputador.solicitarAcceso(urgente);\n" +
            "        ejecutar_simulacion(id);\n" +
            "        supercomputador.liberarAcceso();\n" +
            "        analizar_resultados(id);\n" +
            "    }\n" +
            "}");
        area.setEditable(false);
        area.setLineWrap(false);
        area.setWrapStyleWord(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 11));
        
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new java.awt.Dimension(750, 550));
        JOptionPane.showMessageDialog(
            this,
            scroll,
            "Pseudocódigo - Problema Final",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    private void infoProblemaFinal() {
        JTextArea area = new JTextArea(22, 70);
        area.setText("LOS INVESTIGADORES Y EL SUPERCOMPUTADOR COMPARTIDO\n\n" +
            "PLANTEAMIENTO DEL PROBLEM:\n" +
            "En un centro de investigación científica hay un supercomputador compartido utilizado por\n" +
            "varios investigadores (proyectos o hilos). Cada investigador realiza simulaciones o análisis\n" +
            "que requieren tres tipos de recursos:\n\n" +
            "RECURSOS DEL SISTEMA:\n" +
            "  • Nodos de cómputo (C) – procesadores dedicados para cálculos intensivos: 5 unidades\n" +
            "  • Memoria compartida (M) – bloques de memoria temporal para resultados: 10 bloques\n" +
            "  • Canales de red (R) – para enviar/recibir datos de experimentos remotos: 3 conexiones\n\n" +
            "El sistema debe coordinar a los investigadores para evitar conflictos, sobrecarga o bloqueo\n" +
            "de recursos.\n\n" +
            "OBJETIVOS DE SINCRONIZACIÓN:\n" +
            "  1. Exclusión mutua: recursos (nodos, memoria, canales) solo pueden ser usados por un\n" +
            "     investigador a la vez\n" +
            "  2. Sin interbloqueo: nadie puede quedarse con un recurso parcial y esperar indefinidamente\n" +
            "     por otro\n" +
            "  3. Priorización controlada: los proyectos urgentes deben avanzar antes, pero sin inanición\n" +
            "     de los demás\n" +
            "  4. Uso eficiente: el supercomputador no debe permanecer ocioso si hay investigadores\n" +
            "     esperando\n" +
            "  5. Liberación ordenada: los recursos deben devolverse coordinadamente al terminar cada\n" +
            "     simulación\n\n" +
            "PRIORIDADES:\n" +
            "  • Investigadores 0 y 2: URGENTES (proyectos con plazos de publicación)\n" +
            "  • Investigadores 1, 3 y 4: NORMALES\n\n" +
            "La solución usa un MONITOR con colas de prioridad (colaAlta y colaNormal) para garantizar\n" +
            "que los proyectos urgentes tengan preferencia, pero todos eventualmente accedan.");
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Monospaced", Font.PLAIN, 10));
        
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new java.awt.Dimension(750, 450));
        JOptionPane.showMessageDialog(
            this,
            scroll,
            "Información - Problema Final",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ======== Grafos para problemas de sincronización ========
    abstract class GrafoPanel {
        abstract void dibujar(Graphics2D g2, int width, int height);
        
        // Método auxiliar para dibujar flechas estáticas
        protected void dibujarFlecha(Graphics2D g2, int x1, int y1, int x2, int y2, Color color, String etiqueta) {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.5f));
            
            // Línea simple
            g2.drawLine(x1, y1, x2, y2);
            
            // Punta de flecha
            double angle = Math.atan2(y2 - y1, x2 - x1);
            int arrowSize = 10;
            int x3 = (int) (x2 - arrowSize * Math.cos(angle - Math.PI / 6));
            int y3 = (int) (y2 - arrowSize * Math.sin(angle - Math.PI / 6));
            int x4 = (int) (x2 - arrowSize * Math.cos(angle + Math.PI / 6));
            int y4 = (int) (y2 - arrowSize * Math.sin(angle + Math.PI / 6));
            
            // Relleno de punta
            int[] xp = {x2, x3, x4};
            int[] yp = {y2, y3, y4};
            g2.fillPolygon(xp, yp, 3);
            
            // Etiqueta
            if (etiqueta != null && !etiqueta.isEmpty()) {
                int midX = (x1 + x2) / 2;
                int midY = (y1 + y2) / 2;
                
                g2.setColor(new Color(45, 45, 45, 200));
                g2.fillRect(midX - 25, midY - 12, 50, 24);
                g2.setColor(color);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(etiqueta);
                g2.drawString(etiqueta, midX - textWidth / 2, midY + 5);
            }
        }
    }

    // Grafo para Productor-Consumidor
    class GrafoProductorConsumidor extends GrafoPanel {
        private TanqueAgua tanque;
        private volatile boolean productorActivo = false;
        private volatile boolean consumidorActivo = false;
        private volatile boolean productorBloqueado = false;
        private volatile boolean consumidorBloqueado = false;
        
        void setTanque(TanqueAgua t) { this.tanque = t; }
        void setProductorActivo(boolean activo) { this.productorActivo = activo; }
        void setConsumidorActivo(boolean activo) { this.consumidorActivo = activo; }
        void setProductorBloqueado(boolean bloq) { this.productorBloqueado = bloq; }
        void setConsumidorBloqueado(boolean bloq) { this.consumidorBloqueado = bloq; }
        
        @Override
        void dibujar(Graphics2D g2, int width, int height) {
            int cx = width / 2;
            
            // Título
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Grafo: Productor-Consumidor", 20, 30);
            
            // Obtener nivel del tanque
            int nivel = 0;
            int capacidad = 20;
            if (tanque != null) {
                nivel = tanque.size();
                capacidad = tanque.getCapacidad();
            }
            
            // Nodo principal: Buffer (arriba, rojo - animado según actividad)
            if (productorActivo || consumidorActivo) {
                float pulse = (float)(0.8f + 0.2f * Math.sin(System.currentTimeMillis() / 300.0));
                g2.setColor(new Color(255, (int)(100 * pulse), (int)(100 * pulse)));
            } else {
                g2.setColor(new Color(220, 60, 60));
            }
            g2.fillOval(cx - 40, 80, 80, 80);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Buffer", cx - 20, 120);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            g2.drawString(nivel + "/" + capacidad, cx - 15, 135);
            
            // Threads abajo como nodos (igual que filósofos)
            int yNodos = 300;
            
            // Productor (R0) - verde, cambia según estado
            Color colorProductor;
            String emojiProductor = "";
            if (productorActivo) {
                colorProductor = new Color(100, 255, 100); // Verde brillante activo
                emojiProductor = "⚡";
            } else if (productorBloqueado) {
                // Parpadeo naranja si bloqueado
                float pulse = (float)(0.5f + 0.5f * Math.sin(System.currentTimeMillis() / 200.0));
                colorProductor = new Color((int)(255 * pulse), (int)(150 * pulse), 0);
                emojiProductor = "⏸";
            } else {
                colorProductor = new Color(80, 200, 120); // Verde normal
            }
            
            g2.setColor(colorProductor);
            g2.fillOval(cx - 100, yNodos - 30, 60, 60);
            g2.setColor(Color.BLACK);
            g2.drawOval(cx - 100, yNodos - 30, 60, 60);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString("R0", cx - 80, yNodos + 5);
            
            // Emoji de estado
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
            g2.drawString(emojiProductor, cx - 115, yNodos - 35);
            
            // Etiqueta
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.drawString("Productor", cx - 107, yNodos - 40);
            
            // Flecha desde Buffer (siempre visible, cambia color según actividad)
            Color colorFlechaProd = productorActivo ? new Color(100, 255, 100) : 
                                    productorBloqueado ? new Color(255, 150, 0) : 
                                    new Color(100, 100, 100);
            dibujarFlecha(g2, cx - 20, 160, cx - 70, yNodos - 30, colorFlechaProd, "");
            
            // Consumidor (R1) - azul, cambia según estado
            Color colorConsumidor;
            String emojiConsumidor = "";
            if (consumidorActivo) {
                colorConsumidor = new Color(100, 150, 255); // Azul brillante activo
                emojiConsumidor = "⚡";
            } else if (consumidorBloqueado) {
                // Parpadeo naranja si bloqueado
                float pulse = (float)(0.5f + 0.5f * Math.sin(System.currentTimeMillis() / 200.0 + 0.5));
                colorConsumidor = new Color((int)(255 * pulse), (int)(150 * pulse), 0);
                emojiConsumidor = "⏸";
            } else {
                colorConsumidor = new Color(0, 100, 200); // Azul normal
            }
            
            g2.setColor(colorConsumidor);
            g2.fillOval(cx + 40, yNodos - 30, 60, 60);
            g2.setColor(Color.BLACK);
            g2.drawOval(cx + 40, yNodos - 30, 60, 60);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString("R1", cx + 60, yNodos + 5);
            
            // Emoji de estado
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
            g2.drawString(emojiConsumidor, cx + 25, yNodos - 35);
            
            // Etiqueta
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.drawString("Consumidor", cx + 37, yNodos - 40);
            
            // Flecha desde Buffer
            dibujarFlecha(g2, cx + 20, 160, cx + 70, yNodos - 30, 
                consumidorActivo ? new Color(100, 150, 255) : 
                consumidorBloqueado ? new Color(255, 150, 0) :
                new Color(100, 100, 100), "");
            
            // Leyenda dinámica
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            String estado = "";
            if (productorActivo) estado = "⚡ Productor activo";
            else if (consumidorActivo) estado = "⚡ Consumidor activo";
            else if (productorBloqueado) estado = "⏸ Productor bloqueado (buffer lleno)";
            else if (consumidorBloqueado) estado = "⏸ Consumidor bloqueado (buffer vacío)";
            else estado = "En espera";
            
            g2.drawString(estado + " | Nivel: " + nivel + "/" + capacidad, 20, height - 20);
        }
    }

    // Grafo para Filósofos
    class GrafoFilosofos extends GrafoPanel {
        private DiningSim sim;
        
        void setSim(DiningSim s) { this.sim = s; }
        
        @Override
        void dibujar(Graphics2D g2, int width, int height) {
            int cx = width / 2;
            int N = 5;
            
            // Título
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Grafo: Cena de los Filósofos", 20, 30);
            
            // Obtener estados
            Estado[] estados = null;
            int comiendo = 0;
            if (sim != null) {
                sim.lock.lock();
                try {
                    estados = Arrays.copyOf(sim.state, N);
                    for (Estado e : estados) {
                        if (e == Estado.COMIENDO) comiendo++;
                    }
                } finally {
                    sim.lock.unlock();
                }
            }
            
            // Nodo principal: Mesa (arriba, rojo - pulsa si alguien come)
            if (comiendo > 0) {
                float pulse = (float)(0.8f + 0.2f * Math.sin(System.currentTimeMillis() / 300.0));
                g2.setColor(new Color(255, (int)(100 * pulse), (int)(100 * pulse)));
            } else {
                g2.setColor(new Color(220, 60, 60));
            }
            g2.fillOval(cx - 40, 80, 80, 80);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Mesa", cx - 20, 120);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            g2.drawString(comiendo + " comiendo", cx - 30, 135);
            
            // Filósofos abajo como recursos
            int[] filosX = {cx - 200, cx - 100, cx, cx + 100, cx + 200};
            int filosY = 300;
            
            for (int i = 0; i < N; i++) {
                // Color según estado (dinámico)
                Color colorFilosofo;
                String emoji = "";
                if (estados != null && estados[i] == Estado.COMIENDO) {
                    colorFilosofo = new Color(100, 255, 100); // Verde brillante comiendo
                    emoji = "🍽";
                } else if (estados != null && estados[i] == Estado.HAMBRIENTO) {
                    // Parpadeo para hambriento
                    float pulse = (float)(0.5f + 0.5f * Math.sin(System.currentTimeMillis() / 200.0 + i));
                    colorFilosofo = new Color((int)(255 * pulse), (int)(150 * pulse), 0); // Naranja parpadeante
                    emoji = "😫";
                } else {
                    colorFilosofo = new Color(150, 150, 200); // Gris pensando
                    emoji = "💭";
                }
                
                g2.setColor(colorFilosofo);
                g2.fillOval(filosX[i] - 30, filosY - 30, 60, 60);
                g2.setColor(Color.BLACK);
                g2.drawOval(filosX[i] - 30, filosY - 30, 60, 60);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString("F" + i, filosX[i] - 8, filosY + 5);
                
                // Emoji de estado
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                g2.drawString(emoji, filosX[i] - 40, filosY - 35);
                
                // Etiqueta
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                String etiqueta = "R" + i;
                g2.drawString(etiqueta, filosX[i] - 8, filosY - 40);
                
                // Flecha desde Mesa a Filósofo (solo si está comiendo)
                if (estados != null && estados[i] == Estado.COMIENDO) {
                    dibujarFlecha(g2, cx, 160, filosX[i], filosY - 30, new Color(100, 255, 100), "");
                } else {
                    dibujarFlecha(g2, cx, 160, filosX[i], filosY - 30, new Color(80, 80, 80), "");
                }
            }
            
            // Leyenda dinámica
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            String estado = "";
            if (estados != null) {
                int pensando = 0, hambrientos = 0;
                for (Estado e : estados) {
                    if (e == Estado.PENSANDO) pensando++;
                    else if (e == Estado.HAMBRIENTO) hambrientos++;
                }
                estado = String.format("💭 Pensando:%d | 😫 Hambrientos:%d | 🍽 Comiendo:%d", pensando, hambrientos, comiendo);
            }
            g2.drawString(estado, 20, height - 20);
        }
    }

    // Grafo para Barbero
    class GrafoBarbero extends GrafoPanel {
        private volatile boolean barberoDurmiendo = true;
        private volatile int clientesEsperando = 0;
        private volatile boolean sillaOcupada = false;
        
        void setBarberoDurmiendo(boolean d) { this.barberoDurmiendo = d; }
        void setClientesEsperando(int n) { this.clientesEsperando = n; }
        void setSillaOcupada(boolean o) { this.sillaOcupada = o; }
        
        @Override
        void dibujar(Graphics2D g2, int width, int height) {
            int cx = width / 2;
            
            // Título
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Grafo: Barbero Dormilón", 20, 30);
            
            // Nodo principal: Barbero (arriba, rojo - cambia según estado)
            if (!barberoDurmiendo) {
                float pulse = (float)(0.8f + 0.2f * Math.sin(System.currentTimeMillis() / 300.0));
                g2.setColor(new Color(255, (int)(100 * pulse), (int)(100 * pulse)));
            } else {
                g2.setColor(new Color(180, 180, 180)); // Gris si duerme
            }
            g2.fillOval(cx - 40, 80, 80, 80);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Barbero", cx - 25, 120);
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            g2.drawString(barberoDurmiendo ? "💤" : "✂️", cx - 8, 135);
            
            // Recursos abajo
            int yRecursos = 300;
            
            // R0 - Silla de corte (cambia color si está ocupada)
            g2.setColor(sillaOcupada ? new Color(255, 200, 100) : new Color(80, 200, 120));
            g2.fillOval(cx - 140, yRecursos - 30, 60, 60);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString("R0", cx - 120, yRecursos + 5);
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.drawString("Silla", cx - 125, yRecursos - 40);
            if (sillaOcupada) {
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
                g2.drawString("👤", cx - 155, yRecursos);
            }
            
            // R3 - Sala espera (intensidad según ocupación)
            int ocupacion1 = Math.min(clientesEsperando, 2);
            Color colorSala1 = ocupacion1 > 0 ? new Color(100, 150, 255) : new Color(80, 200, 120);
            g2.setColor(colorSala1);
            g2.fillOval(cx - 30, yRecursos - 30, 60, 60);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString("R3", cx - 10, yRecursos + 5);
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.drawString("Sala: " + ocupacion1, cx - 20, yRecursos - 40);
            
            // R4 - Sala espera 2
            int ocupacion2 = Math.max(0, clientesEsperando - 2);
            Color colorSala2 = ocupacion2 > 0 ? new Color(100, 150, 255) : new Color(80, 200, 120);
            g2.setColor(colorSala2);
            g2.fillOval(cx + 80, yRecursos - 30, 60, 60);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString("R4", cx + 100, yRecursos + 5);
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.drawString("Sala: " + ocupacion2, cx + 90, yRecursos - 40);
            
            // Clientes esperando (azules, se muestran según cantidad)
            if (clientesEsperando >= 1) {
                float pulse = (float)(0.8f + 0.2f * Math.sin(System.currentTimeMillis() / 400.0));
                g2.setColor(new Color(0, (int)(150 * pulse), 255));
                g2.fillOval(cx - 80, yRecursos + 60, 50, 50);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString("R1", cx - 65, yRecursos + 90);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
                g2.drawString("👤", cx - 90, yRecursos + 75);
            }
            
            if (clientesEsperando >= 2) {
                float pulse = (float)(0.8f + 0.2f * Math.sin(System.currentTimeMillis() / 400.0 + 0.5));
                g2.setColor(new Color(0, (int)(150 * pulse), 255));
                g2.fillOval(cx + 30, yRecursos + 60, 50, 50);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString("R2", cx + 45, yRecursos + 90);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
                g2.drawString("👤", cx + 20, yRecursos + 75);
            }
            
            // Flechas desde Barbero a recursos (activas si hay actividad)
            dibujarFlecha(g2, cx - 20, 160, cx - 110, yRecursos - 30, 
                sillaOcupada ? new Color(255, 200, 100) : new Color(100, 100, 100), "");
            dibujarFlecha(g2, cx, 160, cx, yRecursos - 30, 
                ocupacion1 > 0 ? new Color(100, 150, 255) : new Color(100, 100, 100), "");
            dibujarFlecha(g2, cx + 20, 160, cx + 110, yRecursos - 30, 
                ocupacion2 > 0 ? new Color(100, 150, 255) : new Color(100, 100, 100), "");
            
            // Leyenda dinámica
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            String estado = barberoDurmiendo ? "💤 Barbero durmiendo" : "✂️ Barbero cortando";
            g2.drawString(estado + " | Esperando: " + clientesEsperando, 20, height - 20);
        }
    }

    // Grafo para Fumadores
    class GrafoFumadores extends GrafoPanel {
        private volatile int fumadorActivo = -1;
        private volatile String ingredientesEnMesa = "";
        
        void setFumadorActivo(int f) { this.fumadorActivo = f; }
        void setIngredientesEnMesa(String ing) { this.ingredientesEnMesa = ing; }
        
        @Override
        void dibujar(Graphics2D g2, int width, int height) {
            int cx = width / 2;
            
            // Título
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Grafo: Fumadores", 20, 30);
            
            // Nodo principal: Agente (arriba, rojo - pulsa si hay ingredientes en mesa)
            if (!ingredientesEnMesa.isEmpty()) {
                float pulse = (float)(0.8f + 0.2f * Math.sin(System.currentTimeMillis() / 300.0));
                g2.setColor(new Color(255, (int)(100 * pulse), (int)(100 * pulse)));
            } else {
                g2.setColor(new Color(220, 60, 60));
            }
            g2.fillOval(cx - 40, 80, 80, 80);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Agente", cx - 22, 120);
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            if (!ingredientesEnMesa.isEmpty()) {
                g2.drawString("Puso:", cx - 15, 135);
                g2.drawString(ingredientesEnMesa.split(" \\+ ")[0].substring(0, 3), cx - 15, 145);
            }
            
            // Fumadores abajo como recursos (verdes)
            int[] fumX = {cx - 150, cx, cx + 150};
            int fumY = 300;
            String[] ingredientes = {"Tabaco", "Papel", "Fósforos"};
            
            for (int i = 0; i < 3; i++) {
                // Color según estado
                Color colorFumador;
                if (fumadorActivo == i) {
                    colorFumador = new Color(255, 200, 100); // Naranja fumando
                } else {
                    colorFumador = new Color(80, 200, 120); // Verde esperando
                }
                
                g2.setColor(colorFumador);
                g2.fillOval(fumX[i] - 30, fumY - 30, 60, 60);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString("R" + i, fumX[i] - 8, fumY + 5);
                
                // Emoji de estado
                if (fumadorActivo == i) {
                    g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                    g2.drawString("🚬", fumX[i] - 35, fumY - 35);
                }
                
                // Etiqueta del ingrediente
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString(ingredientes[i], fumX[i] - 22, fumY - 40);
                
                // Flecha desde Agente (activa si está fumando)
                dibujarFlecha(g2, cx, 160, fumX[i], fumY - 30, 
                    fumadorActivo == i ? new Color(255, 200, 100) : new Color(100, 100, 100), "");
            }
            
            // Leyenda dinámica
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            String estado = fumadorActivo >= 0 ? "Fumador " + fumadorActivo + " fumando 🚬" : "Esperando...";
            g2.drawString(estado + " | Mesa: " + (ingredientesEnMesa.isEmpty() ? "vacía" : ingredientesEnMesa), 20, height - 20);
        }
    }

    // Grafo para Lectores-Escritores
    class GrafoLectoresEscritores extends GrafoPanel {
        private volatile int lectoresActivos = 0;
        private volatile boolean escritorActivo = false;
        private volatile int lectoresEsperando = 0;
        private volatile int escritoresEsperando = 0;
        
        void setLectoresActivos(int n) { this.lectoresActivos = n; }
        void setEscritorActivo(boolean activo) { this.escritorActivo = activo; }
        void setLectoresEsperando(int n) { this.lectoresEsperando = n; }
        void setEscritoresEsperando(int n) { this.escritoresEsperando = n; }
        
        @Override
        void dibujar(Graphics2D g2, int width, int height) {
            int cx = width / 2;
            
            // Título
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Grafo: Lectores-Escritores", 20, 30);
            
            // Nodo principal: Recurso compartido (arriba, rojo - pulsa si hay actividad)
            if (lectoresActivos > 0 || escritorActivo) {
                float pulse = (float)(0.8f + 0.2f * Math.sin(System.currentTimeMillis() / 300.0));
                g2.setColor(new Color(255, (int)(100 * pulse), (int)(100 * pulse)));
            } else {
                g2.setColor(new Color(220, 60, 60));
            }
            g2.fillOval(cx - 40, 80, 80, 80);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Recurso", cx - 25, 120);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            if (escritorActivo) {
                g2.drawString("✏️ Escribiendo", cx - 30, 135);
            } else if (lectoresActivos > 0) {
                g2.drawString("👁 " + lectoresActivos + " leyendo", cx - 30, 135);
            }
            
            // Lectores (verdes) abajo - cambian según actividad
            int[] lectX = {cx - 150, cx - 75, cx};
            int lectY = 300;
            for (int i = 0; i < 3; i++) {
                // Color dinámico
                Color colorLector;
                if (i < lectoresActivos) {
                    colorLector = new Color(100, 255, 100); // Verde brillante si está leyendo
                } else {
                    colorLector = new Color(80, 200, 120); // Verde normal
                }
                
                g2.setColor(colorLector);
                g2.fillOval(lectX[i] - 30, lectY - 30, 60, 60);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString("R" + i, lectX[i] - 8, lectY + 5);
                
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString("Lector " + (i+1), lectX[i] - 22, lectY - 40);
                
                // Emoji si está activo
                if (i < lectoresActivos) {
                    g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                    g2.drawString("👁", lectX[i] - 35, lectY - 35);
                }
                
                // Flecha desde Recurso (activa si está leyendo)
                dibujarFlecha(g2, cx - 15, 160, lectX[i], lectY - 30, 
                    i < lectoresActivos ? new Color(100, 255, 100) : new Color(100, 100, 100), "");
            }
            
            // Escritores (azules) abajo - cambian según actividad
            int[] escrX = {cx + 75, cx + 150};
            for (int i = 0; i < 2; i++) {
                // Color dinámico
                Color colorEscritor;
                if (i == 0 && escritorActivo) {
                    colorEscritor = new Color(255, 150, 100); // Naranja brillante si está escribiendo
                } else {
                    colorEscritor = new Color(0, 100, 200); // Azul normal
                }
                
                g2.setColor(colorEscritor);
                g2.fillOval(escrX[i] - 30, lectY - 30, 60, 60);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString("R" + (i+3), escrX[i] - 12, lectY + 5);
                
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString("Escritor " + (i+1), escrX[i] - 27, lectY - 40);
                
                // Emoji si está activo
                if (i == 0 && escritorActivo) {
                    g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                    g2.drawString("✏️", escrX[i] - 35, lectY - 35);
                }
                
                // Flecha desde Recurso (activa si está escribiendo)
                dibujarFlecha(g2, cx + 15, 160, escrX[i], lectY - 30, 
                    (i == 0 && escritorActivo) ? new Color(255, 150, 100) : new Color(100, 100, 100), "");
            }
            
            // Leyenda dinámica
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            String estado = "";
            if (escritorActivo) {
                estado = "✏️ Escritor activo";
            } else if (lectoresActivos > 0) {
                estado = "👁 " + lectoresActivos + " lectores activos";
            } else {
                estado = "Recurso libre";
            }
            String espera = String.format(" | Esperando: L:%d E:%d", lectoresEsperando, escritoresEsperando);
            g2.drawString(estado + espera, 20, height - 20);
        }
    }

    // ======== Sistema de Gráficas Lineales ========
    
    // Clase para almacenar puntos de datos
    static class DataPoint {
        long timestamp;
        double value;
        
        DataPoint(long ts, double val) {
            this.timestamp = ts;
            this.value = val;
        }
    }
    
    // Clase para una serie de datos (línea)
    static class DataSeries {
        String nombre;
        Color color;
        List<DataPoint> puntos;
        int maxPuntos;
        
        DataSeries(String nombre, Color color, int maxPuntos) {
            this.nombre = nombre;
            this.color = color;
            this.puntos = new ArrayList<>();
            this.maxPuntos = maxPuntos;
        }
        
        synchronized void agregarPunto(double valor) {
            puntos.add(new DataPoint(System.currentTimeMillis(), valor));
            if (puntos.size() > maxPuntos) {
                puntos.remove(0);
            }
        }
        
        synchronized List<DataPoint> getPuntos() {
            return new ArrayList<>(puntos);
        }
        
        synchronized void limpiar() {
            puntos.clear();
        }
    }
    
    // Componente de gráfica lineal
    class LineChartPanel extends JPanel {
        private DataSeries serie;
        private String titulo;
        private double minY = 0;
        private double maxY = 100;
        
        LineChartPanel(DataSeries serie, String titulo) {
            this.serie = serie;
            this.titulo = titulo;
            setPreferredSize(new Dimension(600, 250));
            setBackground(new Color(40, 40, 40));
            setOpaque(true);
        }
        
        void setYRange(double min, double max) {
            this.minY = min;
            this.maxY = max;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            int margenX = 60;
            int margenY = 40;
            int grafX = margenX;
            int grafY = margenY;
            int grafW = width - margenX - 20;
            int grafH = height - margenY - 30;
            
            // Fondo del gráfico
            g2.setColor(new Color(50, 50, 50));
            g2.fillRect(grafX, grafY, grafW, grafH);
            
            // Bordes
            g2.setColor(new Color(100, 100, 100));
            g2.drawRect(grafX, grafY, grafW, grafH);
            
            // Líneas de cuadrícula
            g2.setColor(new Color(70, 70, 70));
            g2.setStroke(new BasicStroke(0.5f));
            int numLineas = 5;
            for (int i = 0; i <= numLineas; i++) {
                int y = grafY + (grafH * i) / numLineas;
                g2.drawLine(grafX, y, grafX + grafW, y);
                
                // Etiquetas del eje Y
                double valor = maxY - (maxY - minY) * i / numLineas;
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString(String.format("%.1f", valor), grafX - 50, y + 5);
                g2.setColor(new Color(70, 70, 70));
            }
            
            // Título
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString(titulo, grafX + 10, grafY - 10);
            
            // Datos de la serie
            List<DataPoint> puntos = serie.getPuntos();
            
            if (puntos.size() >= 2) {
                // Normalizar puntos para pantalla
                int[] xPoints = new int[puntos.size()];
                int[] yPoints = new int[puntos.size()];
                
                for (int i = 0; i < puntos.size(); i++) {
                    double valor = puntos.get(i).value;
                    double normalizado = (valor - minY) / (maxY - minY);
                    normalizado = Math.max(0, Math.min(1, normalizado)); // Clamp
                    
                    xPoints[i] = grafX + (grafW * i) / (puntos.size() - 1);
                    yPoints[i] = grafY + grafH - (int)(grafH * normalizado);
                }
                
                // Dibujar línea
                g2.setColor(serie.color);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawPolyline(xPoints, yPoints, puntos.size());
                
                // Dibujar puntos
                g2.setColor(serie.color);
                for (int i = 0; i < puntos.size(); i++) {
                    g2.fillOval(xPoints[i] - 3, yPoints[i] - 3, 6, 6);
                }
                
                // Último valor en la esquina
                if (puntos.size() > 0) {
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Arial", Font.BOLD, 12));
                    g2.drawString("Actual: " + String.format("%.2f", puntos.get(puntos.size()-1).value), 
                                grafX + 10, height - 10);
                }
            } else {
                g2.setColor(Color.GRAY);
                g2.setFont(new Font("Arial", Font.PLAIN, 12));
                g2.drawString("Esperando datos...", grafX + 20, grafY + grafH / 2);
            }
            
            // Nombre de la serie
            g2.setColor(serie.color);
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.drawString("●" + serie.nombre, grafX + 10, grafY + 20);
        }
    }
    
    // Panel carrusel para múltiples gráficas
    class ChartCarouselPanel extends JPanel {
        private List<LineChartPanel> graficas;
        private int indiceActual = 0;
        private JButton btnAnterior, btnSiguiente;
        private JLabel lblIndice;
        
        ChartCarouselPanel() {
            this.graficas = new ArrayList<>();
            setLayout(new BorderLayout());
            setBackground(new Color(40, 40, 40));
            
            // Panel de control superior
            JPanel controlPanel = new JPanel();
            controlPanel.setBackground(new Color(50, 50, 50));
            
            btnAnterior = new JButton("◄ Anterior");
            btnAnterior.setFocusPainted(false);
            btnAnterior.setBackground(new Color(60, 120, 180));
            btnAnterior.setForeground(Color.WHITE);
            btnAnterior.addActionListener(e -> mostrarAnterior());
            
            btnSiguiente = new JButton("Siguiente ►");
            btnSiguiente.setFocusPainted(false);
            btnSiguiente.setBackground(new Color(60, 120, 180));
            btnSiguiente.setForeground(Color.WHITE);
            btnSiguiente.addActionListener(e -> mostrarSiguiente());
            
            lblIndice = new JLabel("Gráfica 1/1");
            lblIndice.setForeground(Color.WHITE);
            lblIndice.setFont(new Font("Arial", Font.BOLD, 12));
            
            controlPanel.add(btnAnterior);
            controlPanel.add(Box.createHorizontalStrut(20));
            controlPanel.add(lblIndice);
            controlPanel.add(Box.createHorizontalStrut(20));
            controlPanel.add(btnSiguiente);
            
            add(controlPanel, BorderLayout.NORTH);
            
            // Panel para la gráfica actual
            JPanel contenedorGrafica = new JPanel(new BorderLayout());
            contenedorGrafica.setBackground(new Color(40, 40, 40));
            contenedorGrafica.setName("contenedorGrafica");
            add(contenedorGrafica, BorderLayout.CENTER);
            
            actualizarIndice();
        }
        
        void agregarGrafica(LineChartPanel grafica) {
            graficas.add(grafica);
            actualizarIndice();
        }
        
        void mostrarAnterior() {
            if (indiceActual > 0) {
                indiceActual--;
                actualizarIndice();
            }
        }
        
        void mostrarSiguiente() {
            if (indiceActual < graficas.size() - 1) {
                indiceActual++;
                actualizarIndice();
            }
        }
        
        private void actualizarIndice() {
            btnAnterior.setEnabled(indiceActual > 0);
            btnSiguiente.setEnabled(indiceActual < graficas.size() - 1);
            
            lblIndice.setText(String.format("Gráfica %d/%d", indiceActual + 1, graficas.size()));
            
            JPanel contenedor = (JPanel) getComponent(1);
            contenedor.removeAll();
            
            if (!graficas.isEmpty()) {
                contenedor.add(graficas.get(indiceActual), BorderLayout.CENTER);
            }
            
            contenedor.revalidate();
            contenedor.repaint();
            repaint();
        }
        
        void limpiarGraficas() {
            for (LineChartPanel g : graficas) {
                g.serie.limpiar();
            }
        }
    }
    
    // Panel para mostrar TODAS las gráficas simultáneamente
    class MultiChartPanel extends JPanel {
        private List<LineChartPanel> graficas;
        
        MultiChartPanel() {
            this.graficas = new ArrayList<>();
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(new Color(40, 40, 40));
        }
        
        void agregarGrafica(LineChartPanel grafica) {
            graficas.add(grafica);
            grafica.setPreferredSize(new Dimension(600, 200));
            grafica.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            add(grafica);
            add(Box.createVerticalStrut(10)); // Espacio entre gráficas
            revalidate();
            repaint();
        }
        
        void limpiarGraficas() {
            for (LineChartPanel g : graficas) {
                g.serie.limpiar();
            }
        }
    }
    
    // ======== Main ========
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Clase no encontrada para LookAndFeel.");
        } catch (InstantiationException e) {
            System.err.println("Error: No se pudo instanciar LookAndFeel.");
        } catch (IllegalAccessException e) {
            System.err.println("Error: Acceso ilegal al LookAndFeel.");
        } catch (UnsupportedLookAndFeelException e) {
            System.err.println("Error: LookAndFeel no soportado.");
        }
        SwingUtilities.invokeLater(() -> {
            ProyectoPCyPoto2025 fr=new ProyectoPCyPoto2025();
            fr.setVisible(true);
            fr.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        });
    }
}
