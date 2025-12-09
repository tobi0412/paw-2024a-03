import React, { useState, useEffect } from 'react';

/**
 * CachedImage component that implements explicit HTTP caching with ETags.
 * This component stores ETags in sessionStorage and sends If-None-Match headers
 * to leverage HTTP 304 Not Modified responses for better performance.
 */
const CachedImage = ({ src, alt, className = '', onError }) => {
    const [imageSrc, setImageSrc] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(false);

    useEffect(() => {
        if (!src) {
            setImageSrc('/media/plato.png');
            setLoading(false);
            return;
        }

        const fetchImage = async () => {
            try {
                setLoading(true);
                setError(false);

                // Get stored ETag for this image URL
                const storedETag = sessionStorage.getItem(`etag_${src}`);
                console.log(`[CachedImage] DEBUG - Retrieved ETag from storage:`, storedETag);
                console.log(`[CachedImage] DEBUG - Storage key:`, `etag_${src}`);

                const headers = {
                    'Accept': 'image/*' // Required to match server's @Produces annotation
                };

                // TEMPORARY: Disable ETag caching until backend is fixed
                // TODO: Re-enable after backend deployment
                /*
                if (storedETag) {
                    headers['If-None-Match'] = storedETag;
                    console.log(`[CachedImage] Sending If-None-Match: ${storedETag}`);
                }
                */
                console.log(`[CachedImage] ETag caching temporarily disabled`);


                const response = await fetch(src, {
                    method: 'GET',
                    headers: headers,
                    credentials: 'include' // Include cookies for authentication
                });

                if (response.status === 304) {
                    // Image hasn't changed, browser cache is valid
                    // Just use the URL directly, browser will serve from cache
                    console.log(`[CachedImage] 304 Not Modified for ${src}`);
                    setImageSrc(src);
                } else if (response.ok) {
                    // New image or updated image
                    const newETag = response.headers.get('ETag');
                    console.log(`[CachedImage] DEBUG - All response headers:`, Array.from(response.headers.entries()));
                    console.log(`[CachedImage] DEBUG - ETag header value:`, newETag);
                    console.log(`[CachedImage] DEBUG - ETag type:`, typeof newETag);

                    if (newETag) {
                        sessionStorage.setItem(`etag_${src}`, newETag);
                        console.log(`[CachedImage] Stored ETag for ${src}: ${newETag}`);
                        console.log(`[CachedImage] DEBUG - Verified stored value:`, sessionStorage.getItem(`etag_${src}`));
                    } else {
                        console.warn(`[CachedImage] No ETag received for ${src}`);
                    }

                    // Create object URL from blob for display
                    const blob = await response.blob();
                    const objectUrl = URL.createObjectURL(blob);
                    setImageSrc(objectUrl);

                    // Clean up object URL when component unmounts
                    return () => URL.revokeObjectURL(objectUrl);
                } else {
                    throw new Error(`HTTP ${response.status}`);
                }
            } catch (err) {
                console.error(`[CachedImage] Error loading image ${src}:`, err);
                setError(true);
                setImageSrc('/media/plato.png');
                if (onError) {
                    onError(err);
                }
            } finally {
                setLoading(false);
            }
        };

        fetchImage();
    }, [src, onError]);

    if (loading) {
        return (
            <div className={`cached-image-loading ${className}`}>
                <div className="loading-spinner-small"></div>
            </div>
        );
    }

    return (
        <img
            src={imageSrc || '/media/plato.png'}
            alt={alt}
            className={className}
            onError={(e) => {
                if (!error) {
                    e.target.src = '/media/plato.png';
                    setError(true);
                    if (onError) {
                        onError(new Error('Image load error'));
                    }
                }
            }}
        />
    );
};

export default CachedImage;
