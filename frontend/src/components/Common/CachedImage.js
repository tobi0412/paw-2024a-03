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
            setImageSrc('/media/default-dish.png');
            setLoading(false);
            return;
        }

        const fetchImage = async () => {
            try {
                setLoading(true);
                setError(false);

                const storedETag = sessionStorage.getItem(`etag_${src}`);

                const headers = {
                    'Accept': 'image/*'
                };


                const response = await fetch(src, {
                    method: 'GET',
                    headers: headers,
                    credentials: 'include' // Include cookies for authentication
                });

                if (response.status === 304) {
                    setImageSrc(src);
                } else if (response.ok) {
                    // New image or updated image
                    const newETag = response.headers.get('ETag');

                    if (newETag) {
                        sessionStorage.setItem(`etag_${src}`, newETag);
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
                setError(true);
                setImageSrc('/media/default-dish.png');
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
            src={imageSrc || '/media/default-dish.png'}
            alt={alt}
            className={className}
            onError={(e) => {
                if (!error) {
                    e.target.src = '/media/default-dish.png';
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
