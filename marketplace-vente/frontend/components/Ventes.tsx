import { enDinars, type Bilan, type Statut, type Vente } from '@/lib/api';
import { SuiviSaga } from './SuiviSaga';

const LIBELLES: Record<Statut, string> = {
  EN_ATTENTE: 'En attente',
  STOCK_RESERVE: 'Stock réservé',
  CONCLUE: 'Conclue',
  ANNULEE: 'Annulée',
};

const enDate = (iso: string) =>
  new Date(iso).toLocaleString('fr-FR', { day: 'numeric', month: 'long', hour: '2-digit', minute: '2-digit' });

type Props = { ventes: Vente[] | null; bilan: Bilan | null; annuler: (id: string) => void };

export function Ventes({ ventes, bilan, annuler }: Props) {
  return (
    <section id="ventes" className="ventes" aria-labelledby="titre-ventes">
      <h2 id="titre-ventes">Mes ventes</h2>
      {bilan && (
        <dl className="bilan">
          <div><dt>Ventes conclues</dt><dd>{bilan.ventesConclues}</dd></div>
          <div><dt>Chiffre d’affaires</dt><dd>{enDinars(bilan.chiffreAffaires)}</dd></div>
          <div><dt>Commission</dt><dd>{enDinars(bilan.commission)}</dd></div>
          <div className="gain"><dt>Votre gain</dt><dd>{enDinars(bilan.gain)}</dd></div>
        </dl>
      )}
      {ventes?.length === 0 && <p className="vide">Aucune vente. Son suivi s’affichera ici, étape par étape.</p>}
      {ventes?.map(v => (
        <article key={v.id} className="vente">
          <div className="vente-tete">
            <h3>{v.lignes.map(l => `${l.quantite} × ${l.nom}`).join(', ')}</h3>
            <strong>{enDinars(v.total)}</strong>
          </div>
          <p className="vente-info">
            <span className={`statut ${v.statut}`}>{LIBELLES[v.statut]}</span>
            {enDate(v.dateCreation)}, client n° {v.clientId}, livraison à {v.adresse.ville}
            {v.statut === 'CONCLUE' && <>, gain de {enDinars(v.gain)}</>}
          </p>
          <SuiviSaga vente={v} />
          {v.motifAnnulation && <p className="motif">{v.motifAnnulation}</p>}
          {v.statut === 'CONCLUE' && (
            <button className="discret" onClick={() => annuler(v.id)}>Annuler et rembourser le client</button>
          )}
        </article>
      ))}
    </section>
  );
}
