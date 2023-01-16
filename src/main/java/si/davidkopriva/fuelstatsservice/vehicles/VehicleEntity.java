package si.davidkopriva.fuelstatsservice.vehicles;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicle")
public class VehicleEntity {

  @Id @GeneratedValue private long id;

  @Column(nullable = false)
  private String make;

  @Column(nullable = false)
  private String model;

  @Column(columnDefinition = "text")
  private String image;

  public VehicleEntity() {}

  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }

  public String getMake() {
    return make;
  }

  public void setMake(String make) {
    this.make = make;
  }

  public String getModel() {
    return model;
  }

  public void setModel(String model) {
    this.model = model;
  }

  public String getImage() {
    return image;
  }

  public void setImage(String image) {
    this.image = image;
  }
}
