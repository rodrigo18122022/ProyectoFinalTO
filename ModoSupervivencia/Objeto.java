package ModoSupervivencia;
class Objeto{
  private String nombre;
  protected int fuerza;
  protected int agilidad;
  protected int inteligencia;
  protected String imagen;
  
  public Objeto(String nombre, int fuerza, int agilidad, int inteligencia, String rutaImagen){
    this.nombre = nombre;
    this.fuerza = fuerza;
    this.agilidad = agilidad;
    this.inteligencia = inteligencia;
    this.imagen = rutaImagen;
  }
  
  public void setNombre(String nombre){
    this.nombre = nombre;
  }
  
  public String getNombre(){
    return this.nombre;
  }
  
  public void setFuerza(int fuerza){
    this.fuerza = fuerza;
  }
  
  public int getFuerza(){
    return this.fuerza;
  }
  
  public void setAgilidad(int agilidad){
    this.agilidad = agilidad;
  }
  
  public int getAgilidad(){
    return this.agilidad;
  }
  
  public void setInteligencia(int inteligencia){
    this.inteligencia = inteligencia;
  }
  
  public int getInteligencia(){
    return this.inteligencia;
  }

  public String getImagen(){
    return this.imagen;
  }
  
  public double nivelPoder(){
    return (this.agilidad + this.fuerza) * 1.0 / this.inteligencia;
  }
 
  @Override
  public boolean equals(Object o){
    if (this == o) return true;
    if (!(o instanceof Objeto)) return false;
    Objeto obj = (Objeto) o;
    return this.getNombre().equals(obj.getNombre());
  }

  @Override
  public int hashCode(){
    return this.getNombre().hashCode();
  }
  public void mostrarObjeto(){
    System.out.println("Nombre: " + getNombre() + " - Nivel Poder: " + nivelPoder());
  }
}

