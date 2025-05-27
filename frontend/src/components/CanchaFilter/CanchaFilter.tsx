import { useState } from "react";
import styles from "./CanchaFilter.module.css";

interface CanchaFilterProps {
  onZonaChange: (zona: string) => void;
  currentZona: string;
}

const ZONAS = [
  "Todas las zonas",
  "Norte",
  "Sur", 
  "Este",
  "Oeste",
  "Centro",
  "Palermo",
  "Villa Crespo",
  "San Telmo",
  "Puerto Madero"
];

export const CanchaFilter = ({ onZonaChange, currentZona }: CanchaFilterProps) => {
  return (
    <div className={styles.container}>
      <div className={styles.filterGroup}>
        <label htmlFor="zona-select" className={styles.label}>
          Filtrar por zona:
        </label>
        <select
          id="zona-select"
          value={currentZona}
          onChange={(e) => onZonaChange(e.target.value)}
          className={styles.select}
        >
          {ZONAS.map((zona) => (
            <option key={zona} value={zona === "Todas las zonas" ? "" : zona}>
              {zona}
            </option>
          ))}
        </select>
      </div>
    </div>
  );
};