import { useState, type FormEvent } from 'react';
import { enDinars, type Offre, type Produit } from '@/lib/api';
import { Illustration } from './Illustration';

function Stock({ stock }: { stock: number | undefined }) {
  if (stock === undefined) return <span className="stock">Stock inconnu</span>;
  if (stock === 0) return <span className="stock faible">Épuisé</span>;
  if (stock <= 3) return <span className="stock faible">Plus que {stock}</span>;
  return <span className="stock">{stock} en stock</span>;
}

type Actions = {
  vendre: (offreId: number) => void;
  changerPrix: (offreId: number, prix: number, remise: number) => Promise<boolean>;
  retirer: (offreId: number) => void;
};

function CarteOffre({ offre, stock, vendre, changerPrix, retirer }: { offre: Offre; stock: number | undefined } & Actions) {
  const [edition, setEdition] = useState(false);

  async function valider(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const champs = new FormData(e.currentTarget);
    if (await changerPrix(offre.id, Number(champs.get('prix')), Number(champs.get('remise')))) setEdition(false);
  }

  return (
    <li className="offre">
      <Illustration nom={offre.nom} />
      <div className="offre-texte">
        <h3>{offre.nom}</h3>
        <Stock stock={stock} />
      </div>
      {edition ? (
        <form className="offre-edition" onSubmit={valider}>
          <label>Prix (DT)<input name="prix" type="number" min="0.001" max="100000" step="0.001" defaultValue={offre.prix} required autoFocus /></label>
          <label>Remise (%)<input name="remise" type="number" min="0" max="50" step="1" defaultValue={offre.remise} required /></label>
          <button className="principal">Enregistrer</button>
          <button type="button" onClick={() => setEdition(false)}>Fermer</button>
        </form>
      ) : (
        <>
          <div className="offre-vente">
            <span className="prix">
              {enDinars(offre.prixDeVente)}
              {offre.remise > 0 && <small><s>{enDinars(offre.prix)}</s> −{offre.remise} %</small>}
            </span>
            <button disabled={stock === 0} onClick={() => vendre(offre.id)} aria-label={`Vendre ${offre.nom}`}>Vendre</button>
          </div>
          <div className="offre-gestion">
            <button className="discret" onClick={() => setEdition(true)} aria-label={`Changer le prix de ${offre.nom}`}>Changer le prix</button>
            <button className="discret" onClick={() => retirer(offre.id)} aria-label={`Retirer ${offre.nom} de la vente`}>Retirer</button>
          </div>
        </>
      )}
    </li>
  );
}

type Props = Actions & {
  offres: Offre[] | null;
  produits: Produit[] | null;
  publier: (produitId: number, prix: number) => void;
};

export function Offres({ offres, produits, publier, ...actions }: Props) {
  const aPublier = offres && produits?.filter(p => !offres.some(o => o.produitId === p.id));

  function valider(e: FormEvent<HTMLFormElement>, produitId: number) {
    e.preventDefault();
    publier(produitId, Number(new FormData(e.currentTarget).get('prix')));
  }

  return (
    <section className="offres" aria-labelledby="titre-offres">
      <h2 id="titre-offres">Mes offres</h2>
      {!offres && <p className="vide">Chargement des offres…</p>}
      {offres?.length === 0 && <p className="vide">Aucun produit en vente. Choisissez-en un dans le catalogue ci-dessous.</p>}
      <ul className="grille">
        {offres?.map(o => (
          <CarteOffre key={o.id} offre={o} stock={produits?.find(p => p.id === o.produitId)?.stock} {...actions} />
        ))}
      </ul>

      {aPublier && aPublier.length > 0 && (
        <div className="a-publier">
          <h2>À mettre en vente</h2>
          <ul>
            {aPublier.map(p => (
              <li key={p.id}>
                <Illustration nom={p.nom} />
                <div>
                  <h3>{p.nom}</h3>
                  <Stock stock={p.stock} />
                </div>
                <form onSubmit={e => valider(e, p.id)}>
                  <label>Votre prix (DT)<input name="prix" type="number" min="0.001" max="100000" step="0.001" defaultValue={p.prix} required /></label>
                  <button aria-label={`Mettre en vente ${p.nom}`}>Mettre en vente</button>
                </form>
              </li>
            ))}
          </ul>
        </div>
      )}
    </section>
  );
}
