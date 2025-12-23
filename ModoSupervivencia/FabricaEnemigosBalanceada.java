package ModoSupervivencia;
// Archivo: FabricaEnemigosBalanceada.java
public class FabricaEnemigosBalanceada implements FabricaEnemigos {
    
    @Override
    public Personaje crearEnemigoBasico(int nivel) {
        // 1. Cálculo de stats base para este nivel
        int poderBase = 8 + (nivel * 3); // Daño moderado
        int vidaBase = 60 + (nivel * 10); // Vida: Nv1=70, Nv2=80...
        
        Personaje enemigo;
        
        // 2. Creación y asignación de rangos según tipo
        if (nivel % 3 == 0) {
            enemigo = new Espadachin("Guerrero Nv" + nivel, 'M', 30, 1.8, 80, 
                                   poderBase, "enemigos/guerrero.png");
            enemigo.setRangoAtaque(1);      // Melé
            enemigo.setRangoMovimiento(3);  // Movimiento estándar
        } else if (nivel % 3 == 1) {
            enemigo = new Arquero("Arquero Nv" + nivel, 'F', 28, 1.7, 65, 
                                poderBase, "enemigos/arquero.png");
            enemigo.setRangoAtaque(2);      // Rango largo
            enemigo.setRangoMovimiento(3);
        } else {
            enemigo = new Escudero("Escudero Nv" + nivel, 'M', 32, 1.75, 85, 
                                 poderBase, "enemigos/escudero.png");
            enemigo.setRangoAtaque(1);
            enemigo.setRangoMovimiento(2);  // Lento pero tanque
            vidaBase += 20; // El escudero tiene un bonus de vida
        }
        
        // 3. ASIGNACIÓN FINAL DE STATS
        enemigo.setPoder(poderBase);
        enemigo.setVidaMaxima(vidaBase);
        enemigo.setVida(vidaBase); // Llenar la vida al máximo
        
        return enemigo;
    }
    
    @Override
    public Personaje crearEnemigoElite(int nivel) {
        // Stats más altos para élites
        int poderBase = 15 + (nivel * 5);
        int vidaBase = 120 + (nivel * 15); // Mucha más vida que el básico
        
        Personaje enemigo;
        String[] nombresElite = {"Campeón", "Veterano", "Guardia Real", "Asesino"};
        String nombre = nombresElite[nivel % nombresElite.length] + " Nv" + nivel;
        
        if (nivel % 2 == 0) {
            enemigo = new Espadachin(nombre, 'M', 35, 1.85, 90, 
                                   poderBase, "enemigos/guerrero_elite.png");
            enemigo.setRangoAtaque(1);
            enemigo.setRangoMovimiento(4); // Se mueven más rápido
        } else {
            enemigo = new Arquero(nombre, 'F', 30, 1.75, 70, 
                                poderBase, "enemigos/arquero_elite.png");
            enemigo.setRangoAtaque(5);     // Rango extremo
            enemigo.setRangoMovimiento(3);
        }
        
        // ASIGNACIÓN
        enemigo.setPoder(poderBase);
        enemigo.setVidaMaxima(vidaBase);
        enemigo.setVida(vidaBase);
        enemigo.setStamina(120); // Más stamina para atacar más seguido
        
        return enemigo;
    }
    
    @Override
    public Personaje crearJefe(int nivel) {
        // Stats masivos para el Jefe
        int poderBase = 25 + (nivel * 5);
        int vidaBase = 400 + (nivel * 50); // Un tanque de vida (Raid Boss)
        
        String[] nombresJefes = {"Dragón Escamado", "Titán de Piedra", "Rey Demonio", "Señor de la Guerra"};
        String nombre = nombresJefes[(nivel/5) % nombresJefes.length];
        
        // El jefe suele ser un Espadachín gigante o personalizado
        Espadachin jefe = new Espadachin(nombre, 'M', 40, 2.0, 120, 
                                       poderBase, "enemigos/jefe.png");
        
        // CONFIGURACIÓN DE JEFE
        jefe.setPoder(poderBase);
        jefe.setVidaMaxima(vidaBase);
        jefe.setVida(vidaBase);
        jefe.setStamina(200);        // Casi nunca se cansa
        jefe.setRangoAtaque(2);      // Alcance ligeramente mejorado
        jefe.setRangoMovimiento(2);  // Lento e imponente
        
        return jefe;
    }
}
