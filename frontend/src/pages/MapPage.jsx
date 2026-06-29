import { useEffect } from 'react';
import { useApp } from '../context/AppContext';
import MapView from '../components/Map/MapView';
import ReportForm from '../components/IssueForm/ReportForm';
import UpvoteModule from '../components/Verification/UpvoteModule';
import issueService from '../services/issueService';

/**
 * Main map page — shows the Leaflet map, the issue report form overlay,
 * and the upvote detail panel.
 */
export default function MapPage() {
  const { setIssues, addNotification } = useApp();

  useEffect(() => {
    loadIssues();
  }, []);

  const loadIssues = async () => {
    try {
      const data = await issueService.getIssues();
      setIssues(data);
    } catch (error) {
      console.warn('Backend not available — running in demo mode');
      // Load demo data for showcase
      setIssues(getDemoIssues());
    }
  };

  return (
    <>
      <MapView />
      <ReportForm />
      <UpvoteModule />
    </>
  );
}

/**
 * Demo issues for showcasing when the backend is not connected.
 */
function getDemoIssues() {
  return [
    {
      id: 1,
      title: 'Deep pothole on MG Road',
      description: 'A large pothole approximately 2 feet wide near the metro station entrance. Multiple vehicles have been damaged.',
      category: 'POTHOLE',
      status: 'VERIFIED',
      severity: 4,
      latitude: 28.6329,
      longitude: 77.2195,
      address: 'MG Road, Near Metro Station',
      imageUrls: [],
      upvoteCount: 12,
      aiCategory: 'POTHOLE',
      aiPriority: 8,
      aiSummary: 'High-priority road hazard requiring immediate repair. Location near metro station increases public safety risk.',
      aiDepartment: 'Public Works - Road Maintenance',
      createdAt: '2026-06-28T10:30:00',
      hasUpvoted: false,
    },
    {
      id: 2,
      title: 'Broken streetlight on Park Avenue',
      description: 'The streetlight has been out for over a week. The area is very dark at night and feels unsafe.',
      category: 'STREETLIGHT',
      status: 'OPEN',
      severity: 3,
      latitude: 28.6100,
      longitude: 77.2270,
      address: 'Park Avenue, Sector 12',
      imageUrls: [],
      upvoteCount: 3,
      aiCategory: 'STREETLIGHT',
      aiPriority: 6,
      aiSummary: 'Non-functional streetlight creating safety concerns. Recommend electrical department inspection.',
      aiDepartment: 'Electrical Maintenance',
      createdAt: '2026-06-27T15:00:00',
      hasUpvoted: false,
    },
    {
      id: 3,
      title: 'Illegal dumping near Central Park',
      description: 'Construction debris and household waste has been illegally dumped near the park entrance.',
      category: 'ILLEGAL_DUMPING',
      status: 'OPEN',
      severity: 5,
      latitude: 28.6180,
      longitude: 77.2050,
      address: 'Near Central Park Main Entrance',
      imageUrls: [],
      upvoteCount: 8,
      aiCategory: 'ILLEGAL_DUMPING',
      aiPriority: 9,
      aiSummary: 'Illegal waste dumping posing environmental and health hazards. High urgency due to proximity to public park.',
      aiDepartment: 'Sanitation & Waste Management',
      createdAt: '2026-06-26T08:00:00',
      hasUpvoted: false,
    },
    {
      id: 4,
      title: 'Water leak at intersection',
      description: 'A continuous water leak from the underground pipe has been flooding the intersection for 3 days.',
      category: 'WATER_LEAK',
      status: 'IN_PROGRESS',
      severity: 4,
      latitude: 28.6250,
      longitude: 77.2150,
      address: 'Ring Road / 5th Cross Junction',
      imageUrls: [],
      upvoteCount: 15,
      aiCategory: 'WATER_LEAK',
      aiPriority: 8,
      aiSummary: 'Underground pipe leak causing intersection flooding. Water department notified for emergency repair.',
      aiDepartment: 'Water & Sewage Department',
      createdAt: '2026-06-25T12:00:00',
      hasUpvoted: false,
    },
    {
      id: 5,
      title: 'Fallen tree blocking sidewalk',
      description: 'A large tree fell during last night\'s storm and is completely blocking the pedestrian path.',
      category: 'FALLEN_TREE',
      status: 'RESOLVED',
      severity: 3,
      latitude: 28.6050,
      longitude: 77.2300,
      address: 'Green Boulevard, Block C',
      imageUrls: [],
      upvoteCount: 6,
      aiCategory: 'FALLEN_TREE',
      aiPriority: 5,
      aiSummary: 'Storm-damaged tree obstructing pedestrian path. Parks department cleared the debris.',
      aiDepartment: 'Parks & Recreation',
      createdAt: '2026-06-24T06:30:00',
      resolvedAt: '2026-06-25T14:00:00',
      hasUpvoted: false,
    },
  ];
}
