import React from 'react';

const LocationTag = ({ location, className = '' }) => {
  if (!location) return null;

  return (
    <div className={`location-tag ${className}`}>
      <span className="location-icon">📍</span>
      <span className="location-text">{location}</span>
    </div>
  );
};

export default LocationTag;
