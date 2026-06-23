package org.fsegs.Gl.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.fsegs.Gl.dto.ChangeVoeuDto;
import org.fsegs.Gl.dto.CreateVoeuDto;
import org.fsegs.Gl.dto.VoeuDto;
import org.fsegs.Gl.entity.VoeuSurveillance;
import org.fsegs.Gl.service.VoeuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/voeux")
public class VoeuController {
	@Autowired
	private  VoeuService voeuService;

	

    

    // -------------------------------------------------------------
    // CREATE (version DTO propre)
    // -------------------------------------------------------------
    @PostMapping("/create")
    public VoeuSurveillance create(@RequestBody CreateVoeuDto dto) {
        return voeuService.createVoeu(dto);
    }

    // -------------------------------------------------------------
    // DELETE
    // -------------------------------------------------------------
    @DeleteMapping("/delete/{voeuId}")
    public String delete(@PathVariable Long voeuId) {
        voeuService.deleteVoeu(voeuId);
        return "Voeu supprimé avec succès.";
    }

    // -------------------------------------------------------------
    // CHANGE Voeu (version stricte)
    // -------------------------------------------------------------
    @PutMapping("/change")
    public VoeuSurveillance change(@RequestBody ChangeVoeuDto dto) {
        return voeuService.changeVoeu(dto);
    }

    // -------------------------------------------------------------
    // VALIDATE ALL (version stricte)
    // -------------------------------------------------------------
    @PutMapping("/validateAll/{enseignantId}")
    public String validateAll(@PathVariable Long enseignantId) {
        voeuService.validateAll(enseignantId);
        return "Tous les voeux ont été validés avec succès.";
    }
    @GetMapping("/enseignant/{enseignantId}")
    public List<VoeuDto> getVoeuxByEnseignant(@PathVariable Long enseignantId) {
        return voeuService.getVoeuxByEnseignant(enseignantId).stream()
                .map(VoeuDto::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public VoeuDto getVoeuById(@PathVariable Long id) {
        return VoeuDto.fromEntity(voeuService.getVoeuById(id));
    }

    // -------------------------------------------------------------
    // GET ALL VOEUX OF AN ENSEIGNANT
    // -------------------------------------------------------------
   
}
