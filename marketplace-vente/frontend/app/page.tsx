'use client';

import { BonDeVente } from '@/components/BonDeVente';
import { Offres } from '@/components/Offres';
import { Ventes } from '@/components/Ventes';
import { useVente } from '@/lib/useVente';

export default function Page() {
  const v = useVente();
  const articles = v.bon.reduce((n, l) => n + l.quantite, 0);

  return (
    <>
      <header className="entete">
        <h1>Marketplace <span>Espace vendeur</span></h1>
        <nav aria-label="Sections">
          <a href="#ventes">Mes ventes</a>
          <a href="#bon" className="lien-bon">Nouvelle vente <b>{articles}</b></a>
        </nav>
      </header>

      {v.pannes.length > 0 && (
        <p className="panne" role="status">
          Service {v.pannes.join(' et ')} injoignable. Nouvel essai automatique.
        </p>
      )}

      <main>
        <Offres
          offres={v.offres}
          produits={v.produits}
          publier={v.publier}
          vendre={id => v.varier(id, 1)}
          changerPrix={v.changerPrix}
          retirer={v.retirer}
        />
        <BonDeVente
          bon={v.bon}
          produits={v.produits}
          tauxCommission={v.bilan?.tauxCommission}
          envoi={v.envoi}
          varier={v.varier}
          enlever={v.enlever}
          vendre={v.vendre}
        />
        <Ventes ventes={v.ventes} bilan={v.bilan} annuler={v.annuler} />
      </main>

      <div className="alerte" role="alert">
        {v.erreur && (
          <p>{v.erreur} <button onClick={v.fermerErreur}>Fermer</button></p>
        )}
      </div>
    </>
  );
}
