import type { FormEvent } from 'react';
import { enDinars, type Adresse, type Produit } from '@/lib/api';
import type { LigneBon } from '@/lib/useVente';

type Props = {
  bon: LigneBon[];
  produits: Produit[] | null;
  tauxCommission: number | undefined;
  envoi: boolean;
  varier: (offreId: number, ecart: number) => void;
  enlever: (offreId: number) => void;
  vendre: (clientId: number, adresse: Adresse) => void;
};

/** Estimation affichée avant l'envoi ; les montants enregistrés sont recalculés par le service Vente. */
export function BonDeVente({ bon, produits, tauxCommission, envoi, varier, enlever, vendre }: Props) {
  const stockDe = (id: number) => produits?.find(p => p.id === id)?.stock ?? Infinity;
  const total = bon.reduce((t, l) => t + l.offre.prixDeVente * l.quantite, 0);
  const commission = tauxCommission === undefined ? null : (total * tauxCommission) / 100;

  function valider(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const champs = new FormData(e.currentTarget);
    const lire = (nom: string) => String(champs.get(nom)).trim();
    vendre(Number(lire('client')), { rue: lire('rue'), ville: lire('ville'), codePostal: lire('codePostal') });
  }

  return (
    <aside id="bon" className="bon" aria-labelledby="titre-bon">
      <h2 id="titre-bon">Nouvelle vente</h2>
      {bon.length === 0 && <p className="vide">Cliquez sur « Vendre » pour ajouter une offre.</p>}
      <ul>
        {bon.map(({ offre, quantite }) => (
          <li key={offre.id}>
            <span className="ligne-nom">{offre.nom}</span>
            <span className="ligne-total">{enDinars(offre.prixDeVente * quantite)}</span>
            <span className="quantite">
              <button onClick={() => varier(offre.id, -1)} aria-label={`Diminuer ${offre.nom}`}>−</button>
              <output aria-label="Quantité">{quantite}</output>
              <button onClick={() => varier(offre.id, 1)} aria-label={`Augmenter ${offre.nom}`}>+</button>
            </span>
            <button className="discret" onClick={() => enlever(offre.id)} aria-label={`Enlever ${offre.nom}`}>Enlever</button>
            {quantite > stockDe(offre.produitId) && (
              <span className="avertissement">
                {stockDe(offre.produitId)} en stock : le Catalogue refusera la vente.
              </span>
            )}
          </li>
        ))}
      </ul>
      <dl className="totaux">
        <div><dt>Payé par le client</dt><dd>{enDinars(total)}</dd></div>
        {commission !== null && (
          <>
            <div><dt>Commission ({tauxCommission} %)</dt><dd>− {enDinars(commission)}</dd></div>
            <div className="gain"><dt>Votre gain</dt><dd>{enDinars(total - commission)}</dd></div>
          </>
        )}
      </dl>
      <form onSubmit={valider}>
        <label className="large">Numéro du client<input name="client" type="number" min="1" step="1" defaultValue="1" required /></label>
        <label className="large">Rue<input name="rue" defaultValue="1 rue de Marseille" required /></label>
        <label>Ville<input name="ville" defaultValue="Tunis" required /></label>
        <label>Code postal<input name="codePostal" defaultValue="1000" inputMode="numeric" required /></label>
        <button className="principal large" disabled={envoi || bon.length === 0}>
          {envoi ? 'Envoi…' : 'Enregistrer la vente'}
        </button>
      </form>
    </aside>
  );
}
