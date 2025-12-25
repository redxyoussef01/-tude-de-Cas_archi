import React, { useState, useEffect } from 'react';
import { Container, Typography, Box, Tabs, Tab, TextField, Button, Paper, List, ListItem, ListItemText, IconButton } from '@mui/material';
import DeleteIcon from '@mui/icons-material/Delete';
import axios from 'axios';

function App() {
    const [tab, setTab] = useState(0);
    const [reservations, setReservations] = useState([]);
    const [formData, setFormData] = useState({ client: { nom: '', prenom: '', email: '', telephone: '' }, dateDebut: '2025-01-01', dateFin: '2025-01-10', preferences: 'None' });

    const fetchReservations = async () => {
        if (tab === 0) { // REST
            try {
                const res = await axios.get('/api/reservations');
                setReservations(res.data);
            } catch (e) { console.error(e); }
        } else { // GraphQL
            const query = `
            query {
                reservations {
                    id dateDebut dateFin preferences
                    client { nom prenom email }
                }
            }
          `;
            try {
                const res = await axios.post('/graphql', { query });
                if (res.data.data) setReservations(res.data.data.reservations);
            } catch (e) { console.error(e); }
        }
    };

    useEffect(() => {
        fetchReservations();
        const interval = setInterval(fetchReservations, 5000); // Polling for updates
        return () => clearInterval(interval);
    }, [tab]);

    const handleSubmit = async () => {
        if (tab === 0) { // REST
            await axios.post('/api/reservations', formData);
        } else { // GraphQL
            const query = `
            mutation Create($client: ClientInput, $start: String, $end: String, $pref: String) {
                createReservation(client: $client, dateDebut: $start, dateFin: $end, preferences: $pref) {
                    id
                }
            }
          `;
            await axios.post('/graphql', {
                query,
                variables: {
                    client: formData.client,
                    start: formData.dateDebut,
                    end: formData.dateFin,
                    pref: formData.preferences
                }
            });
        }
        fetchReservations();
    };

    const handleDelete = async (id) => {
        if (tab === 0) { // REST
            await axios.delete(`/api/reservations/${id}`);
        } else { // GraphQL
            const query = `
            mutation Delete($id: ID!) {
                deleteReservation(id: $id)
            }
          `;
            await axios.post('/graphql', { query, variables: { id } });
        }
        fetchReservations();
    }

    return (
        <Container maxWidth="md">
            <Box sx={{ my: 4 }}>
                <Typography variant="h4" component="h1" gutterBottom align="center" sx={{ fontWeight: 'bold', color: '#2c3e50', mb: 4 }}>
                    Hotel Reservation Platform
                </Typography>
                <Paper elevation={3} sx={{ borderRadius: 2 }}>
                    <Tabs value={tab} onChange={(e, v) => setTab(v)} variant="fullWidth" indicatorColor="primary" textColor="primary">
                        <Tab label="REST API (Spring Boot)" />
                        <Tab label="GraphQL (Apollo Server)" />
                    </Tabs>
                </Paper>

                <Paper sx={{ p: 4, mt: 3, borderRadius: 2 }} elevation={1}>
                    <Typography variant="h6" gutterBottom color="primary">Create New Reservation</Typography>
                    <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2, mt: 2 }}>
                        <TextField label="Nom" value={formData.client.nom} onChange={e => setFormData({ ...formData, client: { ...formData.client, nom: e.target.value } })} fullWidth size="small" />
                        <TextField label="Prénom" value={formData.client.prenom} onChange={e => setFormData({ ...formData, client: { ...formData.client, prenom: e.target.value } })} fullWidth size="small" />
                        <TextField label="Email" value={formData.client.email} onChange={e => setFormData({ ...formData, client: { ...formData.client, email: e.target.value } })} fullWidth size="small" />
                        <TextField label="Telephone" value={formData.client.telephone} onChange={e => setFormData({ ...formData, client: { ...formData.client, telephone: e.target.value } })} fullWidth size="small" />
                        <TextField label="Date Début" value={formData.dateDebut} onChange={e => setFormData({ ...formData, dateDebut: e.target.value })} fullWidth size="small" />
                        <TextField label="Date Fin" value={formData.dateFin} onChange={e => setFormData({ ...formData, dateFin: e.target.value })} fullWidth size="small" />
                        <TextField label="Preferences" value={formData.preferences} onChange={e => setFormData({ ...formData, preferences: e.target.value })} fullWidth size="small" sx={{ gridColumn: 'span 2' }} multiline rows={2} />
                        <Button variant="contained" onClick={handleSubmit} sx={{ gridColumn: 'span 2', mt: 1, py: 1.5, fontWeight: 'bold' }}>Create Reservation</Button>
                    </Box>
                </Paper>

                <Box sx={{ mt: 4 }}>
                    <Typography variant="h5" gutterBottom sx={{ borderBottom: '2px solid #eee', pb: 1 }}>current Reservations</Typography>
                    <List sx={{ bgcolor: 'white', borderRadius: 2, border: '1px solid #eee' }}>
                        {reservations.length === 0 && <Typography sx={{ p: 2, fontStyle: 'italic', color: 'gray' }}>No reservations found.</Typography>}
                        {reservations.map(res => (
                            <ListItem key={res.id} divider secondaryAction={
                                <IconButton edge="end" onClick={() => handleDelete(res.id)} color="error">
                                    <DeleteIcon />
                                </IconButton>
                            }>
                                <ListItemText
                                    primary={
                                        <Typography variant="subtitle1" fontWeight="bold">
                                            {res.client?.nom} {res.client?.prenom}
                                            <Typography component="span" variant="body2" color="text.secondary" sx={{ ml: 1 }}>#{res.id}</Typography>
                                        </Typography>
                                    }
                                    secondary={
                                        <Box component="span" sx={{ display: 'block', mt: 0.5 }}>
                                            <Typography component="span" variant="body2" color="text.primary">
                                                {res.dateDebut} — {res.dateFin}
                                            </Typography>
                                            <br />
                                            <Typography component="span" variant="caption" color="text.secondary">
                                                Pref: {res.preferences || 'None'}
                                            </Typography>
                                        </Box>
                                    }
                                />
                            </ListItem>
                        ))}
                    </List>
                </Box>
            </Box>
        </Container>
    );
}

export default App;
