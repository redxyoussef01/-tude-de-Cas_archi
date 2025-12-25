import { ApolloServer } from '@apollo/server';
import { startStandaloneServer } from '@apollo/server/standalone';
import pg from 'pg';

const { Pool } = pg;

const pool = new Pool({
  user: 'postgres',
  host: 'postgres',
  database: 'hotel_db',
  password: 'password',
  port: 5432,
});

const typeDefs = `#graphql
  type Client {
    id: ID!
    nom: String
    prenom: String
    email: String
    telephone: String
  }

  type Chambre {
    id: ID!
    type: String
    prix: Float
  }

  type Reservation {
    id: ID!
    client: Client
    chambre: Chambre
    dateDebut: String
    dateFin: String
    preferences: String
  }

  input ClientInput {
    nom: String
    prenom: String
    email: String
    telephone: String
  }

  type Query {
    getReservation(id: ID!): Reservation
    reservations: [Reservation]
  }

  type Mutation {
    createReservation(client: ClientInput, dateDebut: String, dateFin: String, preferences: String): Reservation
    deleteReservation(id: ID!): Boolean
  }
`;

const resolvers = {
  Query: {
    getReservation: async (_, { id }) => {
      try {
        const res = await pool.query('SELECT * FROM reservation WHERE id = $1', [id]);
        if (res.rows.length === 0) return null;
        const r = res.rows[0];
        
        // Manual hydration (or use JOIN in query)
        const clientRes = await pool.query('SELECT * FROM client WHERE id = $1', [r.client_id]);
        return { 
            id: r.id,
            dateDebut: r.date_debut,
            dateFin: r.date_fin,
            preferences: r.preferences,
            client: clientRes.rows[0]
        };
      } catch (e) {
          console.error(e);
          return null;
      }
    },
    reservations: async () => {
       const res = await pool.query('SELECT * FROM reservation LIMIT 50');
       const output = [];
       for (let r of res.rows) {
           const clientRes = await pool.query('SELECT * FROM client WHERE id = $1', [r.client_id]);
           output.push({
               id: r.id,
               dateDebut: r.date_debut,
               dateFin: r.date_fin,
               preferences: r.preferences,
               client: clientRes.rows[0]
           });
       }
       return output;
    }
  },
  Mutation: {
    createReservation: async (_, args) => {
      const client = await pool.connect();
      try {
        await client.query('BEGIN');
        
        const c = args.client;
        const clientRes = await client.query(
            'INSERT INTO client (nom, prenom, email, telephone) VALUES ($1, $2, $3, $4) RETURNING id, nom, prenom, email, telephone',
            [c.nom, c.prenom, c.email, c.telephone]
        );
        const savedClient = clientRes.rows[0];

        const res = await client.query(
            'INSERT INTO reservation (client_id, date_debut, date_fin, preferences) VALUES ($1, $2, $3, $4) RETURNING id, date_debut, date_fin, preferences',
            [savedClient.id, args.dateDebut, args.dateFin, args.preferences]
        );
        const savedRes = res.rows[0];
        
        await client.query('COMMIT');
        
        return {
            id: savedRes.id,
            dateDebut: savedRes.date_debut,
            dateFin: savedRes.date_fin,
            preferences: savedRes.preferences,
            client: savedClient
        };
      } catch (e) {
        await client.query('ROLLBACK');
        console.error(e);
        throw e;
      } finally {
        client.release();
      }
    },
    deleteReservation: async (_, { id }) => {
        await pool.query('DELETE FROM reservation WHERE id = $1', [id]);
        return true;
    }
  },
};

const server = new ApolloServer({
  typeDefs,
  resolvers,
});

const { url } = await startStandaloneServer(server, {
  listen: { port: 4000 },
});

console.log(`🚀  Server ready at: ${url}`);
