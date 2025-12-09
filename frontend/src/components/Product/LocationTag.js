import React from 'react';
import { MapPin } from 'lucide-react';
import { fixEncoding } from '../../utils/encodingUtils';

const LocationTag = ({ location, className = '' }) => {
  if (!location) return null;

  return (
    <div className={`location-tag ${className}`}>
      <MapPin size={16} className="location-icon" />
      <span className="location-text">{fixEncoding(location)}</span>
    </div>
  );
};

export default LocationTag;
