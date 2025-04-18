package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MDMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.PDFMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.URLMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MaterialDtoConverter {
    public static MaterialDTO toDto(Optional<Material> materialOpt) {
        return materialOpt
                .map(MaterialDtoConverter::toDto) // unwrap and call the non-optional version
                .orElseThrow(() -> new IllegalArgumentException("Material not found"));
    }

    // Overloaded method for actual Material object
    public static MaterialDTO toDto(Material material) {
        if (material instanceof URLMaterial urlMaterial) {
            return new URLMaterialDTO(
                    urlMaterial.getId(),
                    urlMaterial.getTitle(),
                    urlMaterial.getDescription(),
                    urlMaterial.getUrl()
            );
        } else if (material instanceof PDFMaterial pdfMaterial) {
            return new PDFMaterialDTO(
                    pdfMaterial.getId(),
                    pdfMaterial.getTitle(),
                    pdfMaterial.getDescription(),
                    pdfMaterial.getFileId(),
                    pdfMaterial.getOriginalFilename(),
                    pdfMaterial.getFileSize()
            );
        } else if (material instanceof MDMaterial mdMaterial) {
            return new MDMaterialDTO(
                    mdMaterial.getId(),
                    mdMaterial.getTitle(),
                    mdMaterial.getDescription(),
                    mdMaterial.getFileId(),
                    mdMaterial.getOriginalFilename()
            );
        }
        throw new IllegalArgumentException("Unknown material type");
    }

    public static MaterialDTO toDtoMain(Material material) {
        MaterialDTO materialDTO;

        switch (material) {
            case URLMaterial urlMaterial -> {
                materialDTO = new MaterialDTO(
                        material
                );
                ;
            }
            case PDFMaterial pdfMaterial -> materialDTO = new MaterialDTO(
                    material
            );
            case MDMaterial mdMaterial -> materialDTO = new MaterialDTO(
                    material
            );
            case null, default -> throw new IllegalArgumentException("Unknown material type");
        }

        return materialDTO;
    }


}