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
   * Converts an Optional Material to a MaterialDTO.
   *
   * <p>If the Optional is empty, an IllegalArgumentException is thrown.
   *
   * @return the corresponding MaterialDTO
   * @throws IllegalArgumentException if the Optional is empty
   */
  public static MaterialDTO toDto(Optional<AbstractMaterial> materialOpt) {
    return materialOpt
        .map(MaterialDtoConverter::toDto) // unwrap and call the non-optional version
        .orElseThrow(() -> new IllegalArgumentException("Material not found"));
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
    if (material instanceof URLMaterial urlMaterial) {
      return new URLMaterialDTO(
          urlMaterial.getId(),
          urlMaterial.getTitle(),
          urlMaterial.getDescription(),
          urlMaterial.getUrl());
    } else if (material instanceof PDFMaterial pdfMaterial) {
      return new PDFMaterialDTO(
          pdfMaterial.getId(),
          pdfMaterial.getTitle(),
          pdfMaterial.getDescription(),
          pdfMaterial.getFileId(),
          pdfMaterial.getOriginalFilename(),
          pdfMaterial.getFileSize());
    } else if (material instanceof MDMaterial mdMaterial) {
      return new MDMaterialDTO(
          mdMaterial.getId(),
          mdMaterial.getTitle(),
          mdMaterial.getDescription(),
          mdMaterial.getFileId(),
          mdMaterial.getOriginalFilename());
    }
    throw new IllegalArgumentException("Unknown material type");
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
    if (material instanceof URLMaterial) {
      return new MaterialDTO(material);
    } else if (material instanceof PDFMaterial) {
      return new MaterialDTO(material);
    } else if (material instanceof MDMaterial) {
      return new MaterialDTO(material);
    } else {
      throw new IllegalArgumentException("Unknown material type");
    }
  }
}
