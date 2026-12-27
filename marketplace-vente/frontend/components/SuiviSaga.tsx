import type { Vente } from '@/lib/api';

type Etat = 'fait' | 'actif' | 'attente' | 'echec' | 'compense';
type Etape = { titre: string; etat: Etat };

/** Traduit le statut de la vente en trois étapes, une par transaction locale (T1, T2, T3). */
function etapes({ statut, motifAnnulation }: Vente): Etape[] {
  const creee: Etape = { titre: 'Vente créée', etat: 'fait' };
  switch (statut) {
    case 'EN_ATTENTE':
      return [creee, { titre: 'Réservation du stock', etat: 'actif' }, { titre: 'Paiement', etat: 'attente' }];
    case 'STOCK_RESERVE':
      return [creee, { titre: 'Stock réservé', etat: 'fait' }, { titre: 'Paiement en cours', etat: 'actif' }];
    case 'CONCLUE':
      return [creee, { titre: 'Stock réservé', etat: 'fait' }, { titre: 'Paiement accepté', etat: 'fait' }];
    case 'ANNULEE':
      if (motifAnnulation?.startsWith('Annulée par le vendeur'))
        return [creee, { titre: 'Stock rendu', etat: 'compense' }, { titre: 'Client remboursé', etat: 'compense' }];
      if (motifAnnulation?.startsWith('Paiement'))
        return [creee, { titre: 'Stock rendu', etat: 'compense' }, { titre: 'Paiement refusé', etat: 'echec' }];
      return [creee, { titre: 'Stock refusé', etat: 'echec' }, { titre: 'Paiement non demandé', etat: 'attente' }];
  }
}

const SIGNES: Record<Etat, string> = { fait: '✓', actif: '', attente: '', echec: '✕', compense: '↺' };

export function SuiviSaga({ vente }: { vente: Vente }) {
  return (
    <ol className="saga" aria-label="Étapes de la vente">
      {etapes(vente).map((e, i) => (
        <li key={i} className={e.etat} aria-current={e.etat === 'actif' ? 'step' : undefined}>
          <span className="point" aria-hidden="true">{SIGNES[e.etat]}</span>
          {e.titre}
        </li>
      ))}
    </ol>
  );
}
