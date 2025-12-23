package ModoSupervivencia;
class Escudo extends Objeto{
  private int nivelDefensa;
  public Escudo(String nombre, int fuerza, int agilidad, int inteligencia, String imagen, int nivelDefensa){
    super(nombre, fuerza, agilidad, inteligencia, imagen);
    this.nivelDefensa = nivelDefensa;
  }
  
  public void setNivelDefensa(int nivelDefensa){
    this.nivelDefensa = nivelDefensa;
  }
  
  public int getNivelDefensa(){
    return this.nivelDefensa;
  }
  
  public double nivelPoder(){
    return ((agilidad + fuerza) * 1.0 / inteligencia) + nivelDefensa;
  }
}
