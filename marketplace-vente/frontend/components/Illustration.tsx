import type { ReactNode } from 'react';

/** Le Catalogue ne fournit pas d'image : on dessine le produit d'après son nom. */
const DESSINS: [RegExp, ReactNode][] = [
  [/casque/i, <>
    <path d="M52 82V66a48 48 0 0 1 96 0v16" className="trait epais" />
    <rect x="40" y="72" width="24" height="42" rx="11" className="plein" />
    <rect x="136" y="72" width="24" height="42" rx="11" className="plein" />
    <path d="M64 80v26M136 80v26" className="trait clair" />
  </>],
  [/clavier/i, <>
    <rect x="28" y="42" width="144" height="60" rx="8" className="plein" />
    {[0, 1, 2].map(r => Array.from({ length: 9 }, (_, i) => (
      r === 2 && i > 2 && i < 7 ? null
        : <rect key={`${r}-${i}`} x={37 + i * 14.2} y={51 + r * 15} width="11" height="11" rx="2.5" className={r === 0 && i === 0 ? 'vif' : 'touche'} />
    )))}
    <rect x="79.6" y="81" width="53.6" height="11" rx="2.5" className="touche" />
  </>],
  [/écran/i, <>
    <rect x="38" y="22" width="124" height="76" rx="6" className="plein" />
    <rect x="44" y="28" width="112" height="64" rx="2" className="touche" />
    <path d="M44 78l32-28 24 20 20-14 36 30v4a2 2 0 0 1-2 2H46a2 2 0 0 1-2-2z" className="vif" />
    <path d="M100 98v16M76 116h48" className="trait epais" />
  </>],
  [/souris/i, <>
    <path d="M100 32V14" className="trait" />
    <rect x="70" y="32" width="60" height="88" rx="30" className="plein" />
    <path d="M70 68h60M100 32v36" className="trait clair" />
    <rect x="95" y="44" width="10" height="18" rx="5" className="vif" />
  </>],
];

const COLIS = <>
  <path d="M48 52l52-22 52 22v50l-52 20-52-20z" className="plein" />
  <path d="M48 52l52 20 52-20M100 72v50" className="trait clair" />
  <path d="M74 41l52 21v18" className="trait orange" />
</>;

export function Illustration({ nom }: { nom: string }) {
  const dessin = DESSINS.find(([motif]) => motif.test(nom))?.[1] ?? COLIS;
  return <svg className="illustration" viewBox="0 0 200 136" aria-hidden="true">{dessin}</svg>;
}
