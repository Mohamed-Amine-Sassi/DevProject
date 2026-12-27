/** Types JSON renvoyés par la gateway, et appels HTTP. */
export type Produit = { id: number; nom: string; prix: number; stock: number };

export type Offre = { id: number; produitId: number; nom: string; prix: number; remise: number; prixDeVente: number };

export type Adresse = { rue: string; ville: string; codePostal: string };
export type Statut = 'EN_ATTENTE' | 'STOCK_RESERVE' | 'CONCLUE' | 'ANNULEE';
export type Vente = {
  id: string;
  clientId: number;
  statut: Statut;
  motifAnnulation: string | null;
  total: number;
  commission: number;
  gain: number;
  adresse: Adresse;
  dateCreation: string;
  lignes: { offreId: number; nom: string; prixUnitaire: number; quantite: number }[];
};
export type NouvelleVente = {
  id: string;
  clientId: number;
  adresse: Adresse;
  articles: { offreId: number; quantite: number }[];
};

export type Bilan = {
  ventesConclues: number;
  chiffreAffaires: number;
  commission: number;
  gain: number;
  tauxCommission: number;
};

/** Pas d'authentification dans ce projet : la page utilise toujours le vendeur n° 1. */
const VENDEUR = 1;
const OFFRES = `/vendeurs/${VENDEUR}/offres`;

async function appeler<T>(chemin: string, method = 'GET', corps?: unknown): Promise<T> {
  const r = await fetch('/api' + chemin, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: corps === undefined ? undefined : JSON.stringify(corps),
  });
  const json = await r.json().catch(() => null); // une panne peut renvoyer autre chose que du JSON
  if (!r.ok) throw new Error(json?.detail ?? `Service indisponible (${r.status}). Réessayez dans un instant.`);
  return json as T;
}

export const api = {
  produits: () => appeler<Produit[]>('/produits'),
  offres: () => appeler<Offre[]>(OFFRES),
  ventes: () => appeler<Vente[]>(`/ventes?vendeurId=${VENDEUR}`),
  bilan: () => appeler<Bilan>(`/ventes/bilan?vendeurId=${VENDEUR}`),
  publier: (produitId: number, prix: number) => appeler<Offre>(OFFRES, 'POST', { produitId, prix }),
  changerPrix: (offreId: number, prix: number, remise: number) =>
    appeler<Offre>(`${OFFRES}/${offreId}`, 'PUT', { prix, remise }),
  retirer: (offreId: number) => appeler<Offre>(`${OFFRES}/${offreId}`, 'DELETE'),
  vendre: (vente: NouvelleVente) => appeler<Vente>('/ventes', 'POST', { ...vente, vendeurId: VENDEUR }),
  annuler: (id: string) => appeler<Vente>(`/ventes/${id}/annulation`, 'POST'),
};

/** 1 dinar = 1000 millimes, donc trois décimales. */
export const enDinars = (montant: number) =>
  montant.toLocaleString('fr-FR', { minimumFractionDigits: 3, maximumFractionDigits: 3 }) + ' DT';
