package com.trinity;

import com.trinity.dados.Configuracoes;
import com.trinity.dados.ModoDeTela;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfiguracoesTest {

    @Test
    void padroesQuandoOTextoEstaVazio() {
        Configuracoes c = Configuracoes.deTexto("");
        assertEquals(0.8f, c.getVolumeSom());
        assertEquals(0.6f, c.getVolumeMusica());
        assertFalse(c.isModoDaltonico());
        assertFalse(c.isModoDesempenho());
        assertEquals(Configuracoes.FPS_PADRAO, c.getLimiteFps());
    }

    @Test
    void limiteDeFpsAceitaSoAsOpcoesEPersiste() {
        Configuracoes c = new Configuracoes();
        for (int opcao : Configuracoes.OPCOES_FPS) {
            c.setLimiteFps(opcao);
            assertEquals(opcao, Configuracoes.deTexto(c.paraTexto()).getLimiteFps());
        }
        assertThrows(IllegalArgumentException.class, () -> c.setLimiteFps(75));
        assertEquals(Configuracoes.FPS_PADRAO, Configuracoes.deTexto("fps=75").getLimiteFps()); // inválido: padrão
        assertEquals(Configuracoes.FPS_ILIMITADO, Configuracoes.deTexto("fps=0").getLimiteFps());
    }

    @Test
    void modoDeTelaPersisteEPadraoEhJanela() {
        assertEquals(ModoDeTela.JANELA, new Configuracoes().getModoDeTela());
        assertEquals(ModoDeTela.CHEIA_SEM_BORDAS, new Configuracoes().getModoTelaCheia());

        Configuracoes c = new Configuracoes();
        c.setModoDeTela(ModoDeTela.CHEIA_COM_BORDAS);
        c.setModoTelaCheia(ModoDeTela.CHEIA_COM_BORDAS);
        Configuracoes lida = Configuracoes.deTexto(c.paraTexto());
        assertEquals(ModoDeTela.CHEIA_COM_BORDAS, lida.getModoDeTela());
        assertEquals(ModoDeTela.CHEIA_COM_BORDAS, lida.getModoTelaCheia());

        assertThrows(IllegalArgumentException.class, () -> c.setModoTelaCheia(ModoDeTela.JANELA));
        // valores inválidos no arquivo são ignorados
        assertEquals(ModoDeTela.JANELA, Configuracoes.deTexto("tela=XYZ").getModoDeTela());
        assertEquals(ModoDeTela.CHEIA_SEM_BORDAS, Configuracoes.deTexto("telaCheia=JANELA").getModoTelaCheia());
    }

    @Test
    void salvarELerDevolveOsMesmosValores() {
        Configuracoes original = new Configuracoes();
        original.setVolumeSom(0.25f);
        original.setVolumeMusica(1f);
        original.setModoDaltonico(true);
        original.setModoDesempenho(true);

        Configuracoes lida = Configuracoes.deTexto(original.paraTexto());
        assertEquals(0.25f, lida.getVolumeSom());
        assertEquals(1f, lida.getVolumeMusica());
        assertTrue(lida.isModoDaltonico());
        assertTrue(lida.isModoDesempenho());
    }

    @Test
    void volumeFicaEntreZeroEUm() {
        Configuracoes c = new Configuracoes();
        c.setVolumeSom(7f);
        c.setVolumeMusica(-3f);
        assertEquals(1f, c.getVolumeSom());
        assertEquals(0f, c.getVolumeMusica());
    }

    @Test
    void linhasInvalidasSaoIgnoradasEOsOutrosValoresValem() {
        Configuracoes c = Configuracoes.deTexto("som=abc\nlixo\nmusica=0.5\ndaltonico=true\ndesconhecida=1");
        assertEquals(0.8f, c.getVolumeSom());    // valor inválido: fica o padrão
        assertEquals(0.5f, c.getVolumeMusica());
        assertTrue(c.isModoDaltonico());
    }
}
