import { useState } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { CanchaCard } from "@/components/CanchaCard/CanchaCard";
import { CanchaFilter } from "@/components/CanchaFilter/CanchaFilter";
import { useCanchas } from "@/services/CanchaServices";
import { type Cancha } from "@/models/Cancha";
import styles from "./CanchasScreen.module.css";

export const CanchasScreen = () => {
  const [selectedZona, setSelectedZona] = useState("");
  const { data: canchas, isLoading, error } = useCanchas(selectedZona);

  const handleCanchaSelect = (cancha: Cancha) => {
    console.log("Cancha seleccionada:", cancha);
  };

  if (isLoading) {
    return (
      <CommonLayout>
        <div className={styles.loading}>Cargando canchas...</div>
      </CommonLayout>
    );
  }

  if (error) {
    return (
      <CommonLayout>
        <div className={styles.error}>
          Error al cargar las canchas: {error.message}
        </div>
      </CommonLayout>
    );
  }

  return (
    <CommonLayout>
      <div className={styles.container}>
        <h1 className={styles.title}>Canchas Disponibles</h1>
        
        <CanchaFilter 
          onZonaChange={setSelectedZona}
          currentZona={selectedZona}
        />

        {canchas && canchas.length > 0 ? (
          <div className={styles.grid}>
            {canchas.map((cancha) => (
              <CanchaCard
                key={cancha.id}
                cancha={cancha}
                onSelect={handleCanchaSelect}
              />
            ))}
          </div>
        ) : (
          <div className={styles.empty}>
            No se encontraron canchas{selectedZona && ` en la zona ${selectedZona}`}.
          </div>
        )}
      </div>
    </CommonLayout>
  );
};