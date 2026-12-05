"""Schema, RLS, and secret-hygiene verification tests for FITNESS 1.0."""
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


class TestFitnessSchemaAndSecurity(unittest.TestCase):
    def test_no_permissive_anon_rls_policies(self):
        for rel in ["supabase_schema_v2.sql", "supabase/schema.sql"]:
            sql = (ROOT / rel).read_text(encoding="utf-8")
            self.assertIsNone(re.search(r"CREATE\s+POLICY\b[\s\S]*?\bTO\s+anon\b", sql, re.IGNORECASE), rel)
            self.assertIsNone(re.search(r"CREATE\s+POLICY\b[\s\S]*?USING\s*\(\s*true\s*\)", sql, re.IGNORECASE), rel)
            self.assertIn("SET search_path = ''", sql, rel)
            self.assertIn("(select auth.uid())::text = user_id", sql, rel)

    def test_no_hardcoded_secrets_in_kotlin_sources(self):
        patterns = [
            re.compile(r"eyJhbGci[A-Za-z0-9_-]{10,}"),
            re.compile(r"https://[a-z0-9]{15,}\.supabase\.co"),
            re.compile(r"sk_live_[A-Za-z0-9]{10,}"),
        ]
        for kt in (ROOT / "app/src").rglob("*.kt"):
            text = kt.read_text(encoding="utf-8")
            for pat in patterns:
                self.assertIsNone(pat.search(text), f"Potential secret in {kt.name}")


if __name__ == "__main__":
    unittest.main()
