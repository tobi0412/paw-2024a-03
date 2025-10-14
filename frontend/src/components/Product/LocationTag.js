import React from 'react';
import { fixEncoding } from '../../utils/encodingUtils';

const LocationTag = ({ location, className = '' }) => {
  if (!location) return null;

  return (
    <div className={`location-tag ${className}`}>
      <span className="location-icon">📍</span>
      <span className="location-text">{fixEncoding(location)}</span>
    </div>
  );
};

export default LocationTag;
