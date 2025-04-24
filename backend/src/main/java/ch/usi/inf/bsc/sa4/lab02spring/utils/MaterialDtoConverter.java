package ch.usi.inf.bsc.sa4.lab02spring.utils;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MDMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.PDFMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.URLMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import java.util.Optional;

/**
 * Converts Material entities to their corresponding DTOs and vice versa.
 *
 * <p>This class provides methods to convert between different types of Material entities and their
 * corresponding DTOs. It handles the conversion logic based on the specific type of Material.
 */
public class MaterialDtoConverter {

  /** Make sure not used outside its purpose. */
  private MaterialDtoConverter() {
    throw new IllegalStateException("Utility class");
  }

  /**
   * Converts a Material entity to its corresponding DTO.
   *
   * <p>This method uses pattern matching to determine the specific type of Material and creates the
   * appropriate DTO.
   *
   * @param material the Material entity to convert
   * @return the corresponding MaterialDTO
   * @throws IllegalArgumentException if the material type is unknown
   */
  public static MaterialDTO toDto(AbstractMaterial material) {
    try {
      return material.toDto();
    } catch (Exception e) {
      throw new IllegalArgumentException(e);
    }
  }

  /**
   * Converts a Material entity to its corresponding DTO, but only for the main properties.
   *
   * <p>This method is used when we want to convert a Material entity to a DTO without including the
   * specific content type details.
   *
   * @param material the Material entity to convert
   * @return the corresponding MaterialDTO with main properties only
   * @throws IllegalArgumentException if the material type is unknown
   */
  public static MaterialDTO toDtoMain(AbstractMaterial material) {
    final String materialType = material.getContentType();
    if (materialType == null) {
      throw new IllegalArgumentException("Material type not found");
    } else {
      return new MaterialDTO(material);
    }
  }
}
