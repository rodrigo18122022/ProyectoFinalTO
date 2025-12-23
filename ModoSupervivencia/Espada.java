package ModoSupervivencia;
class Espada extends Objeto{
  private int filo;
  public Espada(String nombre, int fuerza, int agilidad, int inteligencia, String imagen, int filo){
    super(nombre, fuerza, agilidad, inteligencia, imagen);
    this.filo = filo;
  }
  
  public void setFilo(int filo){
    this.filo = filo;
  }
  
  public int getFilo(){
    return this.filo;
  }
  
  public double nivelPoder(){
    return ((agilidad + fuerza) * 1.0 / inteligencia) * filo;
  }
}
