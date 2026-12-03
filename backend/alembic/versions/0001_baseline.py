"""Initial baseline migration.

Revision ID: 0001_baseline
Revises:
Create Date: 2026-12-03 23:30:00
"""

from collections.abc import Sequence

revision: str = "0001_baseline"
down_revision: str | Sequence[str] | None = None
branch_labels: str | Sequence[str] | None = None
depends_on: str | Sequence[str] | None = None


def upgrade() -> None:
    """Establish baseline Alembic tracking before Phase 4 domain tables."""
    pass


def downgrade() -> None:
    """Revert baseline tracking."""
    pass
