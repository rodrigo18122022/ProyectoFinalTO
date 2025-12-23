package ModoSupervivencia;
import java.awt.Color;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;

public class ControladorSupervivencia {
    private ModoSupervivencia modelo;
    private VistaSupervivencia vista;
    
    // Control de Turnos
    private boolean turnoJugador;
    private boolean esperandoSeleccion; // Para evitar doble clic mientras se mueve
    private boolean jugadorSeleccionado = false;

    public ControladorSupervivencia(ModoSupervivencia modelo) {
        this.modelo = modelo;
        this.vista = new VistaSupervivencia(this);
        this.turnoJugador = true;
        this.esperandoSeleccion = true;
    }
    
    public void iniciarJuego() {
    try {
        System.out.println("DEBUG: Iniciando nueva partida..."); // Mensaje de control
        modelo.iniciarNuevaPartida();
        
        System.out.println("DEBUG: Mostrando vista..."); // Mensaje de control
        vista.mostrar();
        
        System.out.println("DEBUG: Actualizando tablero..."); // Mensaje de control
        vista.actualizarTablero(modelo.getJugador(), modelo.getOleadaActualObj().getEnemigos());
        
    } catch (Exception e) {
        // ESTO ES LO IMPORTANTE: Imprime el error real en la consola
        System.err.println("¡ERROR CRÍTICO AL INICIAR!");
        e.printStackTrace(); 
    }
}
    
    // Método llamado desde la Vista al pulsar "COMENZAR"
    public void comenzarNuevaPartida(Personaje jugador) {
        vista.mostrar(); // Hace visible la ventana principal
        vista.actualizarTablero(modelo.getJugador(), modelo.getOleadaActualObj().getEnemigos());
        vista.actualizarCombate("¡La batalla comienza! Turno del Jugador.");
        actualizarZonasPeligro(); 
    }
    
    /**
     * MÉTODO PRINCIPAL: Maneja qué pasa cuando haces clic en una casilla [x][y]
     */
    public void procesarClickTablero(int x, int y) {
        if (!turnoJugador) return;
        
        Personaje jugador = modelo.getJugador();
        Personaje objetivo = modelo.getPersonajeEn(x, y);
        
        // 1. Siempre mostramos info de lo que clicamos (Feedback instantáneo)
        vista.actualizarInspeccion(objetivo);
        
        // CASO A: Clic en MI MISMO (Seleccionar / Deseleccionar)
        if (objetivo == jugador) {
            if (jugadorSeleccionado) {
                // Si ya estaba seleccionado, lo deseleccionamos (cancelar)
                jugadorSeleccionado = false;
                vista.actualizarCombate("Selección cancelada.");
            } else {
                // Seleccionar
                jugadorSeleccionado = true;
                vista.actualizarCombate("Héroe seleccionado. Elige destino o objetivo.");
            }
            actualizarVisualesTablero(); // Método auxiliar abajo
            return;
        }
        
        // CASO B: Clic en OTRO LUGAR (Acción)
        if (jugadorSeleccionado) {
            if (objetivo == null) {
                // Mover
                moverJugador(x, y);
                // Al mover, deseleccionamos automáticamente
                jugadorSeleccionado = false; 
            } else {
                // Atacar
                atacarEnemigo(objetivo);
                // Al atacar, deseleccionamos automáticamente
                jugadorSeleccionado = false;
            }
            actualizarVisualesTablero();
        } 
        else {
            // Si no tenía nada seleccionado y hago clic en un enemigo, 
            // solo lo inspecciono (ya hecho arriba) y aviso.
            if (objetivo != null) {
                vista.actualizarCombate("Objetivo: " + objetivo.getNombre() + ". Selecciona a tu héroe para atacar.");
            }
        }
    }

    // Método auxiliar para mantener la vista limpia y sincronizada
    private void actualizarVisualesTablero() {
        // 1. Pintar base (personajes y vida)
        vista.actualizarTablero(modelo.getJugador(), modelo.getOleadaActualObj().getEnemigos());
        
        // 2. Si hay selección, pintar rangos y borde dorado
        if (jugadorSeleccionado && turnoJugador) {
            Personaje p = modelo.getJugador();
            
            // Ilumina casillas verdes/rojas
            vista.resaltarRangoMovimiento(p.getX(), p.getY(), p.getRangoMovimiento(), p.getRangoAtaque());
            
            // Pone el borde dorado al héroe
            // (Necesitas añadir este método en VistaSupervivencia que llame a casilla.setSeleccionado)
            vista.marcarSeleccionado(p.getX(), p.getY()); 
        }
        
        // 3. Siempre mostrar zonas de peligro de enemigos
        actualizarZonasPeligro();
    }
    
    private void moverJugador(int x, int y) {
        Personaje jugador = modelo.getJugador();
        
        // 1. Calcular distancia (Manhattan o Euclídea simple)
        int distancia = Math.abs(jugador.getX() - x) + Math.abs(jugador.getY() - y);
        
        // 2. Validar Rango de Movimiento
        if (distancia > jugador.getRangoMovimiento()) {
            vista.actualizarCombate("¡Demasiado lejos! Tu rango de movimiento es: " + jugador.getRangoMovimiento());
            return;
        }
        
        // 3. Validar Stamina (Coste por moverse: 5 por casilla)
        int costeStamina = distancia * 5;
        if (jugador.getStamina() < costeStamina) {
            vista.actualizarCombate("No tienes suficiente stamina para moverte ahí.");
            return;
        }
        
        // 4. Ejecutar Movimiento
        if (modelo.moverPersonaje(jugador, x, y)) {
            jugador.setStamina(jugador.getStamina() - costeStamina);
            vista.actualizarTablero(modelo.getJugador(), modelo.getOleadaActualObj().getEnemigos());
            vista.actualizarCombate("Te mueves a la posición [" + x + "," + y + "]");
            
            // Moverse termina el turno (o puedes dejar que ataque después si quieres cambiar reglas)
            finalizarTurnoJugador(); 
        }
    }
    
    private void atacarEnemigo(Personaje enemigo) {
        Personaje jugador = modelo.getJugador();
    
        // USAR MANHATTAN AQUÍ TAMBIÉN
        int distancia = Math.abs(jugador.getX() - enemigo.getX()) + Math.abs(jugador.getY() - enemigo.getY());
        
        if (distancia > jugador.getRangoAtaque()) {
            vista.actualizarCombate("Fuera de alcance. Rango: " + jugador.getRangoAtaque() + " | Distancia: " + distancia);
            
            // Visualmente mostramos por qué falla
            if (jugador.getRangoAtaque() == 1 && distancia == 2) {
                vista.actualizarCombate("(Consejo: No puedes atacar en diagonal con Rango 1)");
            }
            return;
        }
        
        // 3. Ejecutar Ataque (La lógica de stamina y daño está dentro de la clase Personaje)
        // Guardamos la vida antes del ataque para saber si murió
        boolean estabaVivo = enemigo.estaVivo();
        
        jugador.atacar(enemigo); // Esto imprime en consola, necesitamos feedback visual
        vista.actualizarCombate("Atacas a " + enemigo.getNombre() + "!");
        
        if (estabaVivo && !enemigo.estaVivo()) {
            // Si murió tras el ataque
            int index = modelo.getOleadaActualObj().getEnemigos().indexOf(enemigo);
            modelo.enemigoDerrotado(enemigo, index);
            vista.actualizarCombate("¡Has derrotado a " + enemigo.getNombre() + "!");
        }
        
        vista.actualizarTablero(modelo.getJugador(), modelo.getOleadaActualObj().getEnemigos());
        finalizarTurnoJugador();
    }
    
    private void finalizarTurnoJugador() {
        turnoJugador = false;
        esperandoSeleccion = false;
        vista.getInfoFormacionLabel().setText("TURNO ENEMIGO");
        vista.getInfoFormacionLabel().setForeground(java.awt.Color.RED);
        
        // Pequeño delay para que el turno enemigo no sea instantáneo (se vea natural)
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ejecutarTurnoEnemigos();
                ((Timer)e.getSource()).stop();
            }
        });
        timer.setRepeats(false);
        timer.start();
        vista.limpiarPrevisualizacion();
    }

    // Dentro de ControladorSupervivencia.java

    // --- LÓGICA DE IA ENEMIGA MEJORADA ---

    private void ejecutarTurnoEnemigos() {
        List<Personaje> enemigos = modelo.getOleadaActualObj().getEnemigos();
        Personaje jugador = modelo.getJugador();
        
        if (!jugador.estaVivo()) return;

        // Timer para dar sensación de "pensamiento" turno por turno (opcional, aquí simplificado en bloque)
        // En un juego real harías esto con una corrutina o SwingTimer secuencial
        
        for (Personaje enemigo : enemigos) {
            if (!enemigo.estaVivo()) continue;
            
            // 1. CALCULAR DISTANCIA REAL (Manhattan: No permite diagonales tramposas)
            int distancia = calcularDistanciaManhattan(enemigo, jugador);
            
            // 2. DECISIÓN DE LA IA
            boolean puedeAtacar = (distancia <= enemigo.getRangoAtaque());
            
            if (puedeAtacar) {
                // CASO A: Ya estoy a rango -> ATACAR DIRECTAMENTE (Sin moverse)
                realizarAtaqueEnemigo(enemigo, jugador);
            } else {
                // CASO B: No llego -> MOVERSE PRIMERO
                moverEnemigoHaciaJugador(enemigo, jugador);
                
                // Recalcular distancia tras moverse
                int nuevaDistancia = calcularDistanciaManhattan(enemigo, jugador);
                
                // Solo ataca tras moverse si le sobra "fuerza" o es una clase ágil
                // Para balancear: Los enemigos pesados (Escuderos) NO atacan si se mueven mucho
                if (nuevaDistancia <= enemigo.getRangoAtaque()) {
                    realizarAtaqueEnemigo(enemigo, jugador);
                }
            }
        }
        
        // Actualizar vista final
        vista.actualizarTablero(modelo.getJugador(), enemigos);
        vista.actualizarVida(jugador.getVida());
        
        verificarFinTurnoEnemigo();
    }
    
    private void moverEnemigoHaciaJugador(Personaje enemigo, Personaje jugador) {
        int objetivoX = jugador.getX();
        int objetivoY = jugador.getY();
        int actualX = enemigo.getX();
        int actualY = enemigo.getY();
        
        // Rango de movimiento del enemigo (limitado para que no crucen todo el mapa)
        int pasosDisponibles = enemigo.getRangoMovimiento(); // Asegúrate de tener este getter
        if (pasosDisponibles <= 0) pasosDisponibles = 2; // Valor por defecto si falla
        
        // Algoritmo simple de aproximación eje por eje
        // Intentamos acercarnos en el eje con mayor diferencia
        int dx = objetivoX - actualX;
        int dy = objetivoY - actualY;
        
        int nuevoX = actualX;
        int nuevoY = actualY;
        
        // Priorizar eje X si está más lejos, sino eje Y
        if (Math.abs(dx) > Math.abs(dy)) {
            nuevoX += Integer.signum(dx); // Mover +1 o -1 en X
        } else {
            nuevoY += Integer.signum(dy); // Mover +1 o -1 en Y
        }
        
        // Validar si la casilla está ocupada (por otro enemigo o el jugador)
        if (modelo.getPersonajeEn(nuevoX, nuevoY) == null) {
            modelo.moverPersonaje(enemigo, nuevoX, nuevoY);
        } else {
            // Intento alternativo: Si el camino óptimo está bloqueado, intentar el otro eje
            if (Math.abs(dx) > Math.abs(dy)) {
                // Estaba intentando X, probamos Y
                 nuevoY += Integer.signum(dy);
                 nuevoX = actualX; // Restaurar X
            } else {
                // Estaba intentando Y, probamos X
                 nuevoX += Integer.signum(dx);
                 nuevoY = actualY; // Restaurar Y
            }
            
            if (modelo.getPersonajeEn(nuevoX, nuevoY) == null) {
                 modelo.moverPersonaje(enemigo, nuevoX, nuevoY);
            }
        }
    }

    // En ControladorSupervivencia.java

    private void realizarAtaqueEnemigo(Personaje enemigo, Personaje jugador) {
        // --- LÓGICA DE VFX ---
        
        // 1. Detectar si es un Jefe
        boolean esJefe = enemigo.getNombre().toUpperCase().contains("REY") || 
                         enemigo.getNombre().toUpperCase().contains("TITAN") ||
                         enemigo.getNombre().toUpperCase().contains("DRAGON");
        
        // 2. Calcular distancia para saber si es melé o rango
        int distancia = Math.abs(enemigo.getX() - jugador.getX()) + 
                        Math.abs(enemigo.getY() - jugador.getY());
        
        if (esJefe) {
            // Efecto especial para el Jefe
            vista.getPanelEfectos().agregarEfecto(
                new EfectoAplastamiento(jugador.getX(), jugador.getY())
            );
            vista.actualizarCombate("¡" + enemigo.getNombre() + " TE APLASTA!");
        } 
        else if (distancia > 1) {
            // Ataque a distancia (Proyectil)
            vista.getPanelEfectos().agregarEfecto(
                new EfectoProyectilOscuro(enemigo.getX(), enemigo.getY(), jugador.getX(), jugador.getY())
            );
            vista.actualizarCombate(enemigo.getNombre() + " dispara proyectil oscuro!");
        } 
        else {
            // Ataque cuerpo a cuerpo (Garra)
            vista.getPanelEfectos().agregarEfecto(
                new EfectoGarra(jugador.getX(), jugador.getY())
            );
            vista.actualizarCombate(enemigo.getNombre() + " te rasguña!");
        }

        // --- FIN LÓGICA VFX ---

        // Lógica de daño original
        enemigo.atacar(jugador);
        modelo.recibirDano(0); 
    }

    private void verificarFinTurnoEnemigo() {
        if (!modelo.getJugador().estaVivo()) {
            vista.mostrarGameOver(modelo.getPuntuacion(), modelo.getOleadaActual());
        } else {
            // Volver a turno jugador
            turnoJugador = true;
            esperandoSeleccion = true;
            
            // Regeneración de stamina al inicio del turno
            modelo.getJugador().regenerarStamina(10); 
            
            vista.getInfoFormacionLabel().setText("TU TURNO");
            vista.getInfoFormacionLabel().setForeground(java.awt.Color.GREEN);
            vista.actualizarCombate("--- TU TURNO ---");
            actualizarZonasPeligro();
        }
    }
    
    // --- UTILIDAD DE DISTANCIA (IMPORTANTE) ---
    
    /**
     * Calcula la distancia Manhattan (|x1-x2| + |y1-y2|).
     * Esto evita ataques diagonales para rango 1.
     */
    private int calcularDistanciaManhattan(Personaje p1, Personaje p2) {
        return Math.abs(p1.getX() - p2.getX()) + Math.abs(p1.getY() - p2.getY());
    }

    // Asegúrate de actualizar también tus métodos de jugador para usar Manhattan
    // En moverJugador y atacarEnemigo (del jugador) usa también esta lógica.

    // --- Métodos delegados y utilidades ---
    public ModoSupervivencia getModelo() { return modelo; }
    public Tienda getTienda() { return modelo.getTienda(); }
    public boolean esJefe(int indice) { return false; } // Simplificado
    
    // En ControladorSupervivencia.java

public void usarHabilidadEspecial() {
    if (!turnoJugador) return;
    Personaje jugador = modelo.getJugador();

    // Verificar stamina
    int costoHabilidad = 30;
    if (jugador.getStamina() < costoHabilidad) {
        vista.actualizarCombate("¡No tienes suficiente stamina para la habilidad especial! (Requiere " + costoHabilidad + ")");
        return;
    }
    jugador.consumirStamina(costoHabilidad);
    vista.actualizarDatosJugador(jugador);

    // Lógica según la clase del jugador
    if (jugador instanceof Espadachin) {
        habilidadEspadachin((Espadachin) jugador);
    } else if (jugador instanceof Arquero) {
        habilidadArquero((Arquero) jugador);
    } else if (jugador instanceof Escudero) {
        habilidadEscudero((Escudero) jugador);
    }

    vista.actualizarCombate("¡" + jugador.getNombre() + " usa su HABILIDAD ESPECIAL!");
    // La habilidad especial consume el turno
    finalizarTurnoJugador();
}

    // --- IMPLEMENTACIÓN DE HABILIDADES ---

    private void habilidadEspadachin(Espadachin espadachin) {
        // "Ataque circular": Daña a todos los enemigos en rango 2
        int rangoAoE = 2;
        int dañoBase = (int)(espadachin.getPoder() * 1.2); // Daño un poco mayor al normal

        // 1. VFX: Onda expansiva roja/naranja
        vista.getPanelEfectos().agregarEfecto(
            new EfectoOndaExpansiva(espadachin.getX(), espadachin.getY(), rangoAoE, new Color(255, 100, 0))
        );

        // 2. Lógica de Daño
        List<Personaje> enemigos = modelo.getOleadaActualObj().getEnemigos();
        for (Personaje enemigo : enemigos) {
            if (enemigo.estaVivo()) {
                int distancia = Math.max(Math.abs(espadachin.getX() - enemigo.getX()), Math.abs(espadachin.getY() - enemigo.getY()));
                if (distancia <= rangoAoE) {
                    // Aplicar daño
                    vista.actualizarCombate(enemigo.getNombre() + " recibe daño de área (" + dañoBase + ")");
                    enemigo.recibirDano(dañoBase);
                    if (!enemigo.estaVivo()) {
                        modelo.enemigoDerrotado(enemigo, enemigos.indexOf(enemigo));
                    }
                }
            }
        }
        // Actualizar barras de vida en el tablero
        vista.actualizarTablero(espadachin, enemigos);
    }

    private void habilidadArquero(Arquero arquero) {
        // "Lluvia de flechas": Daña a TODOS los enemigos vivos en el mapa
        int dañoPorFlecha = (int)(arquero.getPoder() * 0.7); // Daño menor por ser global

        List<Personaje> enemigos = modelo.getOleadaActualObj().getEnemigos();
        List<Point> objetivosVFX = new ArrayList<>();

        // 1. Recolectar objetivos y aplicar daño
        for (Personaje enemigo : enemigos) {
            if (enemigo.estaVivo()) {
                objetivosVFX.add(new Point(enemigo.getX(), enemigo.getY()));
                
                vista.actualizarCombate("Flecha cae sobre " + enemigo.getNombre() + " (" + dañoPorFlecha + ")");
                enemigo.recibirDano(dañoPorFlecha);
                if (!enemigo.estaVivo()) {
                    modelo.enemigoDerrotado(enemigo, enemigos.indexOf(enemigo));
                }
            }
        }

        // 2. VFX: Impactos cian en todos los objetivos a la vez
        if (!objetivosVFX.isEmpty()) {
            vista.getPanelEfectos().agregarEfecto(
                new EfectoImpacto(objetivosVFX, Color.CYAN)
            );
        }
        vista.actualizarTablero(arquero, enemigos);
    }

    private void habilidadEscudero(Escudero escudero) {
        // "Muro de Hierro": Obtiene un escudo (vida temporal) del 50% de su vida máxima
        int cantidadEscudo = escudero.getMaxVida() / 2;
        
        // 1. Lógica: Aumentamos su vida actual (puede superar el máximo temporalmente)
        // NOTA: Para hacerlo bien, tu clase Personaje debería tener un atributo separado "escudoTemporal".
        // Por ahora, para simplificar, simplemente le curamos por encima del máximo.
        escudero.setVida(escudero.getVida() + cantidadEscudo);
        
        vista.actualizarCombate("¡" + escudero.getNombre() + " obtiene " + cantidadEscudo + " puntos de escudo!");

        // 2. VFX: Icono de escudo subiendo
        vista.getPanelEfectos().agregarEfecto(
            new EfectoBuffEscudo(escudero.getX(), escudero.getY())
        );
        
        vista.actualizarDatosJugador(escudero);
        vista.actualizarTablero(escudero, modelo.getOleadaActualObj().getEnemigos());
    }
    
    public void continuarSiguienteOleada() {
        modelo.iniciarSiguienteOleada();
        vista.actualizarTablero(modelo.getJugador(), modelo.getOleadaActualObj().getEnemigos());
        vista.actualizarOleada(modelo.getOleadaActual());
        vista.actualizarCombate("¡Oleada " + modelo.getOleadaActual() + " iniciada!");
    }
    
    public boolean comprarObjeto(String nombreItem) {
        // Lógica simplificada de compra
        int precio = 50; 
        if (modelo.getOro() >= precio) {
            modelo.restarOro(precio);
            return true;
        }
        return false;
    }
    
    public String getInfoFormacion() {
        return turnoJugador ? "TU TURNO" : "TURNO ENEMIGO";
    }
    public void actualizarZonasPeligro() {
        boolean[][] mapaPeligro = new boolean[8][8];
        List<Personaje> enemigos = modelo.getOleadaActualObj().getEnemigos();
        
        for (Personaje e : enemigos) {
            if (e != null && e.estaVivo()) {
                int rango = e.getRangoAtaque();
                // Si es melé (rango 1) y se puede mover, su zona de peligro es 
                // su movimiento + su ataque. Pero para no saturar, mostramos solo su rango de ataque actual.
                
                for (int i = 0; i < 8; i++) {
                    for (int j = 0; j < 8; j++) {
                        // Distancia Manhattan
                        int dist = Math.abs(e.getX() - i) + Math.abs(e.getY() - j);
                        if (dist <= rango) {
                            mapaPeligro[i][j] = true;
                        }
                    }
                }
            }
        }
        vista.mostrarZonaPeligro(mapaPeligro);
    }

    // Llama a esto desde el MouseListener del botón
    public void previsualizarHabilidad(boolean activar) {
        if (!activar) {
            vista.limpiarPrevisualizacion();
            return;
        }
        
        if (!turnoJugador) return;
        
        Personaje jugador = modelo.getJugador();
        boolean[][] mapaPreview = new boolean[8][8];
        
        if (jugador instanceof Espadachin) {
            // Área circular rango 2 alrededor del jugador
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    int dist = Math.max(Math.abs(jugador.getX() - i), Math.abs(jugador.getY() - j)); // Chebyshev para área cuadrada/circular
                    if (dist <= 2) {
                        mapaPreview[i][j] = true;
                    }
                }
            }
        } 
        else if (jugador instanceof Arquero) {
            // Global: Ilumina donde hay enemigos
            List<Personaje> enemigos = modelo.getOleadaActualObj().getEnemigos();
            for (Personaje e : enemigos) {
                if (e.estaVivo()) {
                    mapaPreview[e.getX()][e.getY()] = true;
                }
            }
        } 
        else if (jugador instanceof Escudero) {
            // Self: Solo se ilumina a sí mismo
            mapaPreview[jugador.getX()][jugador.getY()] = true;
        }
        
        vista.mostrarPrevisualizacion(mapaPreview);
    }
}
