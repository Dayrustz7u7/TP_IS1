import { type Cancha } from "@/models/Cancha";
import styles from "./CanchaCard.module.css";

interface CanchaCardProps {
  cancha: Cancha;
  onSelect: (cancha: Cancha) => void;
}

export const CanchaCard = ({ cancha, onSelect }: CanchaCardProps) => {
  return (
    <div className={styles.card} onClick={() => onSelect(cancha)}>
      <div className={styles.imageContainer}>
        {cancha.foto ? (
          <img src={cancha.foto} alt={cancha.nombre} className={styles.image} />
        ) : (
          <div className={styles.placeholder}>📍</div>
        )}
      </div>
      <div className={styles.content}>
        <h3 className={styles.title}>{cancha.nombre}</h3>
        <p className={styles.zona}>📍 {cancha.zona}</p>
        <div className={styles.details}>
          <span className={styles.detail}>🌱 {cancha.tipoCesped}</span>
          <span className={styles.detail}>
            {cancha.techada ? "🏠 Techada" : "☀️ Abierta"}
          </span>
        </div>
        <p className={styles.ubicacion}>{cancha.ubicacion}</p>
      </div>
    </div>
  );
};