import React, { useState, useEffect, useMemo, useRef } from 'react';

/**
 * CachedImage component that uses browser's unconditional cache.
 * The browser automatically caches images based on Cache-Control: public, max-age headers
 * from the server. No manual ETag handling needed - the browser handles everything.
 * 
 * Memoized to prevent unnecessary re-renders when parent component updates
 * (e.g., when quantity changes, image should not reload).
 */
const CachedImage = ({ src, alt, className = '', onError }) => {
    const [error, setError] = useState(false);
    const [loading, setLoading] = useState(true);
    const imgRef = useRef(null);

    // Use the src directly - browser will handle unconditional caching automatically
    const imageSrc = useMemo(() => src || '/media/default-dish.png', [src]);

    // Reset loading state only when src changes, not on every render
    useEffect(() => {
        setLoading(true);
        setError(false);
        
        // Timeout de seguridad para evitar que el spinner se quede indefinidamente
        const timeout = setTimeout(() => {
            setLoading(false);
        }, 10000); // 10 segundos máximo
        
        return () => clearTimeout(timeout);
    }, [imageSrc]);

    // Callback ref para verificar si la imagen ya está cargada (en caché)
    const setImgRef = (node) => {
        imgRef.current = node;
        if (node) {
            // Si la imagen ya está completa, está cargada desde caché
            if (node.complete && node.naturalHeight !== 0) {
                setLoading(false);
            }
        }
    };

    const handleLoad = () => {
        setLoading(false);
    };

    const handleError = (e) => {
        setLoading(false);
        if (!error) {
            e.target.src = '/media/default-dish.png';
            setError(true);
            if (onError) {
                onError(new Error('Image load error'));
            }
        }
    };

    return (
        <>
            {loading && (
                <div className={`cached-image-loading ${className}`}>
                    <div className="loading-spinner-small"></div>
                </div>
            )}
            <img
                ref={setImgRef}
                src={imageSrc}
                alt={alt}
                className={className}
                onLoad={handleLoad}
                onError={handleError}
                style={{ display: loading ? 'none' : 'block' }}
            />
        </>
    );
};

// Memoize component to prevent re-renders when props haven't changed
export default React.memo(CachedImage);
