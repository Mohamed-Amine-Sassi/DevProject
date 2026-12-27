'use client';

import { useCallback, useEffect, useRef, useState } from 'react';
import { api, type Adresse, type Bilan, type Offre, type Produit, type Vente } from './api';

export type LigneBon = { offre: Offre; quantite: number };

/** Tout l'état de la page : catalogue, offres, bon de vente en préparation, ventes, et les actions du vendeur. */
export function useVente() {
  const [produits, setProduits] = useState<Produit[] | null>(null);
  const [offres, setOffres] = useState<Offre[] | null>(null);
  const [ventes, setVentes] = useState<Vente[] | null>(null);
  const [bilan, setBilan] = useState<Bilan | null>(null);
  const [quantites, setQuantites] = useState<Record<number, number>>({});
  const [pannes, setPannes] = useState<string[]>([]);
  const [erreur, setErreur] = useState('');
  const [envoi, setEnvoi] = useState(false);

  const lecture = useRef(0);
  const file = useRef<Promise<unknown>>(Promise.resolve());
  /** Identifiant de la vente en préparation : gardé après une erreur réseau, pour ne jamais vendre deux fois. */
  const reference = useRef<string | null>(null);

  /** Chaque service est lu séparément : si l'un est en panne, le reste de la page continue de vivre. */
  const charger = useCallback(async () => {
    const numero = ++lecture.current;
    const [p, o, v, b] = await Promise.allSettled([api.produits(), api.offres(), api.ventes(), api.bilan()]);
    if (numero !== lecture.current) return; // une lecture plus récente est partie entre-temps
    if (p.status === 'fulfilled') setProduits(p.value);
    if (o.status === 'fulfilled') setOffres(o.value);
    if (v.status === 'fulfilled') setVentes(v.value);
    if (b.status === 'fulfilled') setBilan(b.value);
    setPannes([
      ...(p.status === 'rejected' ? ['Catalogue'] : []),
      ...([o, v, b].some(r => r.status === 'rejected') ? ['Vente'] : []),
    ]);
  }, []);

  /** La Saga continue après la réponse 202 : on relit les statuts régulièrement pour la suivre. */
  useEffect(() => {
    let minuterie: ReturnType<typeof setTimeout>;
    let monte = true;
    const boucle = async () => {
      await charger();
      if (monte) minuterie = setTimeout(boucle, 1000);
    };
    boucle();
    return () => { monte = false; clearTimeout(minuterie); };
  }, [charger]);

  /** Les actions s'exécutent l'une après l'autre, même si on clique vite. Renvoie true si tout s'est bien passé. */
  const agir = useCallback((action: () => Promise<unknown>): Promise<boolean> => {
    const resultat = file.current.then(async () => {
      setErreur('');
      let reussi = true;
      try {
        await action();
      } catch (e) {
        setErreur((e as Error).message);
        reussi = false;
      }
      await charger();
      return reussi;
    });
    file.current = resultat;
    return resultat;
  }, [charger]);

  /** Seules les offres encore en ligne restent dans le bon, à leur prix actuel. */
  const bon: LigneBon[] = (offres ?? [])
    .filter(o => quantites[o.id])
    .map(offre => ({ offre, quantite: quantites[offre.id] }));

  const varier = (offreId: number, ecart: number) => {
    reference.current = null;
    setQuantites(q => ({ ...q, [offreId]: Math.min(100, Math.max(0, (q[offreId] ?? 0) + ecart)) }));
  };

  const enlever = (offreId: number) => varier(offreId, -100);

  const vendre = async (clientId: number, adresse: Adresse) => {
    setEnvoi(true);
    const id = (reference.current ??= crypto.randomUUID());
    const articles = bon.map(l => ({ offreId: l.offre.id, quantite: l.quantite }));
    if (await agir(() => api.vendre({ id, clientId, adresse, articles }))) {
      reference.current = null;
      setQuantites({});
    }
    setEnvoi(false);
  };

  return {
    produits, offres, ventes, bilan, bon, pannes, erreur, envoi, varier, enlever, vendre,
    fermerErreur: () => setErreur(''),
    publier: (produitId: number, prix: number) => agir(() => api.publier(produitId, prix)),
    changerPrix: (offreId: number, prix: number, remise: number) => agir(() => api.changerPrix(offreId, prix, remise)),
    retirer: (offreId: number) => agir(() => api.retirer(offreId)),
    annuler: (id: string) => agir(() => api.annuler(id)),
  };
}
