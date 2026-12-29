package com.mycompany.service;

import com.mycompany.repository.FeedRepository;
import com.mycompany.repository.PalpiteRepository;
import com.mycompany.repository.PartidaRepository;
import com.mycompany.repository.RankingRepository;
import com.mycompany.repository.UsuarioRepository;
import com.mycompany.model.Palpite;
import com.mycompany.model.Partida;
import com.mycompany.model.Selecao;
import com.mycompany.model.Usuario;
import java.time.LocalDateTime;
import java.util.List;

public class BolaoService {

    private final UsuarioRepository usuarioRepository;
    private final PartidaRepository partidaRepository;
    private final PalpiteRepository palpiteRepository;
    private final RankingRepository rankingRepository;
    private final FeedRepository feedRepository;

    public BolaoService() {
        this(
                new UsuarioRepository(),
                new PartidaRepository(),
                new PalpiteRepository(),
                new RankingRepository(),
                new FeedRepository());
    }

    public BolaoService(
            UsuarioRepository usuarioRepository,
            PartidaRepository partidaRepository,
            PalpiteRepository palpiteRepository,
            RankingRepository rankingRepository,
            FeedRepository feedRepository) {
        this.usuarioRepository = usuarioRepository;
        this.partidaRepository = partidaRepository;
        this.palpiteRepository = palpiteRepository;
        this.rankingRepository = rankingRepository;
        this.feedRepository = feedRepository;
    }

    public Usuario criarUsuario(String nome, String email) {
        Usuario usuario = usuarioRepository.salvar(new Usuario(nome, email));
        feedRepository.registrarEvento("USUARIO", nome, nome + " entrou no bolao.");
        return usuario;
    }

    public Partida criarPartida(Selecao casa, Selecao visitante, LocalDateTime dataHora) {
        Partida partida = partidaRepository.salvar(new Partida(casa, visitante, dataHora));
        feedRepository.registrarEvento(
                "PARTIDA",
                "Sistema",
                casa.getNome() + " x " + visitante.getNome() + " foi cadastrada.");
        return partida;
    }

    public Partida criarPartida(String nomeCasa, String nomeVisitante, LocalDateTime dataHora) {
        return criarPartida(new Selecao(nomeCasa), new Selecao(nomeVisitante), dataHora);
    }

    public Palpite registrarPalpite(Long usuarioId, Long partidaId, int golsCasa, int golsVisitante) {
        Usuario usuario = buscarUsuarioObrigatorio(usuarioId);
        Partida partida = buscarPartidaObrigatoria(partidaId);

        if (!LocalDateTime.now().isBefore(partida.getDataHora())) {
            throw new IllegalStateException("Palpite bloqueado: a partida ja comecou.");
        }

        Palpite palpite = palpiteRepository.salvar(new Palpite(usuario, partida, golsCasa, golsVisitante));
        feedRepository.registrarEvento(
                "PALPITE",
                usuario.getNome(),
                usuario.getNome() + " fez um palpite no jogo "
                        + nomeDaPartida(partida)
                        + " (Placar: " + golsCasa + "x" + golsVisitante + ").");
        return palpite;
    }

    public void encerrarPartida(Long partidaId, int golsCasa, int golsVisitante) {
        Partida partida = buscarPartidaObrigatoria(partidaId);
        partida.setResultado(golsCasa, golsVisitante);
        partidaRepository.atualizar(partida);

        List<Palpite> palpites = palpiteRepository.buscarPorPartida(partidaId);

        for (Palpite palpite : palpites) {
            int pontos = calcularPontos(palpite, golsCasa, golsVisitante);
            palpite.setPontos(pontos);
            palpiteRepository.atualizar(palpite);

            rankingRepository.adicionarPontos(palpite.getUsuario().getNome(), pontos);

            if (pontos > 0) {
                feedRepository.registrarEvento(
                        "CONQUISTA",
                        palpite.getUsuario().getNome(),
                        palpite.getUsuario().getNome()
                                + " acertou o placar em cheio e ganhou "
                                + pontos + " pontos!");
            }
        }

        feedRepository.registrarEvento(
                "PARTIDA_ENCERRADA",
                "Sistema",
                "Resultado oficial: " + nomeDaPartida(partida)
                        + " " + golsCasa + "x" + golsVisitante + ".");
    }

    private int calcularPontos(Palpite palpite, int golsCasa, int golsVisitante) {
        if (palpite.getGolsCasa() == golsCasa && palpite.getGolsVisitante() == golsVisitante) {
            return 50;
        }

        int saldoPalpite = Integer.compare(palpite.getGolsCasa(), palpite.getGolsVisitante());
        int saldoReal = Integer.compare(golsCasa, golsVisitante);

        if (saldoPalpite == saldoReal) {
            return 10;
        }

        return 0;
    }

    private Usuario buscarUsuarioObrigatorio(Long usuarioId) {
        Usuario usuario = usuarioRepository.buscarPorId(usuarioId);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario nao encontrado: " + usuarioId);
        }
        return usuario;
    }

    private Partida buscarPartidaObrigatoria(Long partidaId) {
        Partida partida = partidaRepository.buscarPorId(partidaId);
        if (partida == null) {
            throw new IllegalArgumentException("Partida nao encontrada: " + partidaId);
        }
        return partida;
    }

    private String nomeDaPartida(Partida partida) {
        return partida.getSelecaoCasa().getNome() + " x " + partida.getSelecaoVisitante().getNome();
    }
}
