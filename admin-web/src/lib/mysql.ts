import mysql, { type Pool } from "mysql2/promise";

let cachedPool: Pool | null = null;

export function isMysqlConfigured(): boolean {
  return Boolean(
    process.env.MYSQL_HOST?.trim() &&
      process.env.MYSQL_USER?.trim() &&
      process.env.MYSQL_DATABASE?.trim(),
  );
}

export function getMysqlDatabaseName(): string {
  return process.env.MYSQL_DATABASE?.trim() || "mostajel_db";
}

export function getMysqlPool(): Pool | null {
  if (!isMysqlConfigured()) return null;
  if (!cachedPool) {
    cachedPool = mysql.createPool({
      host: process.env.MYSQL_HOST!.trim(),
      port: Number(process.env.MYSQL_PORT || "3306"),
      database: getMysqlDatabaseName(),
      user: process.env.MYSQL_USER!.trim(),
      password: process.env.MYSQL_PASSWORD || "",
      waitForConnections: true,
      connectionLimit: 10,
      namedPlaceholders: false,
      charset: "utf8mb4",
    });
  }
  return cachedPool;
}
