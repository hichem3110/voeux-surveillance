package org.fsegs.Gl.service;

import java.util.List;

import org.fsegs.Gl.dto.ChangeVoeuDto;
import org.fsegs.Gl.dto.CreateVoeuDto;
import org.fsegs.Gl.entity.VoeuSurveillance;

public interface VoeuService {
	VoeuSurveillance createVoeu(CreateVoeuDto dto);
	void deleteVoeu(Long voeuId);
	VoeuSurveillance changeVoeu(ChangeVoeuDto dto);
	void validateAll(Long enseignantId);
	// Add to VoeuService interface
	List<VoeuSurveillance> getVoeuxByEnseignant(Long enseignantId);
	VoeuSurveillance getVoeuById(Long id);
}
