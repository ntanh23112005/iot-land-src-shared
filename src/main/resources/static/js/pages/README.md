# IoT Management System README

This document outlines the functionality of the IoT management system, covering CRUD operations for **Sensors**, **Users**, **Land Plots**, and **Domains**. The system uses a modular JavaScript architecture with Bootstrap 5.x and custom components.

## Overview

The system provides a web interface for managing IoT sensors, user accounts, land plots, and domains, with features like data tables, detail panels, modals, search filters, and charts.

## Components

- **DetailPanel**: Displays and edits entity details in a side panel.
- **CustomTable**: Renders paginated data tables with configurable columns and actions.
- **CustomModal**: Handles create/edit forms in modals.
- **Toast**: Displays success/error notifications.
- **SearchInput**: Supports advanced filtering and sorting.
- **SensorChartComponent**: Visualizes sensor data (used in Sensors module).

## Modules

### 1. Sensors (`sensor-management.js`)

**Description**: Manages IoT sensors with CRUD operations, history view, and data visualization.

**Key Features**:

- **Table**: Displays sensor details (code, land plot, domain, phone, install date, status) with a "View Details" action.
- **Search**: Filters by sensor code, land plot, domain, phone, status, and sort order.
- **Details**: Shows sensor history with tabs for technical specs (humidity, temperature, pH, etc.), metadata, and charts.
- **CRUD**:
  - **Create**: Modal form to add new sensors (`POST /sensors`).
  - **Update**: Edit panel with pre-filled data (`PUT /sensors/:id`).
  - **Delete**: Confirmation prompt (`DELETE /sensors/:id`).
- **Chart**: Lazy-loaded `SensorChartComponent` in a modal for historical data visualization.
- **API Endpoints**:
  - `/sensors/with-details`: Fetch sensor list.
  - `/sensor-history`: Fetch sensor history.
  - `/sensors/:id/with-domain-and-landplot`: Fetch domain/land plot details.

**Notes**:

- Depends on Bootstrap 5.x and `/js/components/*.js`.
- Ensure `chartModal` is correctly initialized to avoid `modalInstance.open is not a function` errors.

### 2. Users (`user-management.js`)

**Description**: Manages user accounts with role and status handling.

**Key Features**:

- **Table**: Displays user info (code, username, name, phone, email, role, status).
- **Search**: Filters by user code, username, email, phone, role, and status.
- **Details**: Edit panel with user details and associated land plots.
- **CRUD**:
  - **Create**: Modal form for new users (`POST /users`).
  - **Update**: Edit panel (`PUT /users/:id`).
  - **Delete**: Confirmation prompt (`DELETE /users/:id`).
- **API Endpoints**:
  - `/users`: Fetch user list.
  - `/users/:id/landplots`: Fetch user’s land plots.

### 3. Land Plots (`landplot-management.js`)

**Description**: Manages land plots with geographic and domain data.

**Key Features**:

- **Table**: Displays land plot info (code, name, area, soil type, coordinates, domain, phone).
- **Search**: Filters by name, soil type, domain, code, and phone.
- **Details**: Edit panel with land plot and domain details.
- **CRUD**:
  - **Create**: Panel form for new land plots (`POST /landplots/:codeIotDomain/:phoneNumber`).
  - **Update**: Edit panel (`PUT /landplots/:id`).
  - **Delete**: Confirmation prompt (`DELETE /landplots/:id`).
- **API Endpoints**:
  - `/landplots/search`: Fetch land plot list.
  - `/landplots/:id/domain`: Fetch domain info.

### 4. Domains (`domain-management.js`)

**Description**: Manages domains with associated users and sensors.

**Key Features**:

- **Table**: Displays domain info (code, name, description, user details).
- **Search**: Filters by domain code/name, user name, phone, and email.
- **Details**: Edit panel with domain details and sensor list.
- **CRUD**:
  - **Create**: Panel form with phone-based user search (`POST /domains`).
  - **Update**: Edit panel (`PUT /domains/:id`).
  - **Delete**: Confirmation prompt (`DELETE /domains/:id`).
- **API Endpoints**:
  - `/domains`: Fetch domain list.
  - `/domains/:id/sensors`: Fetch sensors.
  - `/domains/find-by-phone/:phone`: Search user by phone.

## Shared Features

- **Navigation**: Clicking "View Details" on sensors redirects to `/sensors` with `selectedId` in localStorage.
- **Error Handling**: Uses `Toast` for API error notifications.
- **Debouncing**: Applied in domain creation for phone search (1-second delay).
- **Dependencies**: Bootstrap 5.x, `/js/components/*.js`, and `App.api` for API calls.

## Notes

- Ensure modal IDs (`chartModal`, `customModal`) match Bootstrap structure.
- Debug chart issues by logging in `SensorChartComponent` and verifying `modalInstance`.
- API responses must follow `{ success: boolean, data: {...} }` format.
