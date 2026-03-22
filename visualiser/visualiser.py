from pathlib import Path
import json
import re

import matplotlib.pyplot as plt
import networkx as nx
import pandas as pd

RUN_PREFIX_FILTER = "run" # should probably be passed as an argument, but hardcoded for now should be fine 

BASE_DIR = Path(__file__).resolve().parent
DATA_DIR = BASE_DIR / "data"
PLOTS_DIR = BASE_DIR / "plots"


def load_state_json(path: Path) -> tuple[dict, nx.Graph, dict[int, int]]:
    with open(path, "r", encoding="utf-8") as f:
        data = json.load(f)

    g = nx.Graph()
    colours: dict[int, int] = {}

    for node in data["nodes"]:
        nid = int(node["id"])
        # Bug, quick fix, change if time
        if "colour" in node:
            c = int(node["colour"])
        else:
            c = int(node["color"])
        g.add_node(nid)
        colours[nid] = c

    for edge in data["edges"]:
        g.add_edge(int(edge["source"]), int(edge["target"]))

    return data.get("meta", {}), g, colours


def load_conflicts_csv(path: Path) -> pd.DataFrame:
    return pd.read_csv(path)

def draw_conflicts_over_time(df: pd.DataFrame, output_path: Path) -> None:
    fig, ax = plt.subplots(figsize=(10, 5.5))

    ax.plot(
        df["generation"],
        df["conflicts"],
        color="#2563EB",
        linewidth=2.4,
        marker="o",
        markersize=3.5,
    )

    ax.set_title("Conflicts over time", fontsize=14, fontweight="bold")
    ax.set_xlabel("Generation")
    ax.set_ylabel("Num Conflicting edges")
    ax.grid(True, alpha=0.3)

    fig.tight_layout()
    fig.savefig(output_path, dpi=200, bbox_inches="tight")
    plt.close(fig)


def draw_conflicts_across_seeds(seed_frames: dict[int, pd.DataFrame], output_path: Path) -> None:
    fig, ax = plt.subplots(figsize=(10.5, 6.0))

    for seed, df in sorted(seed_frames.items()):
        ax.plot(
            df["generation"],
            df["conflicts"],
            linewidth=1.5,
            alpha=0.8,
            label=f"seed {seed}",
        )

    ax.set_title("Conflicts over time across seeds", fontsize=14, fontweight="bold")
    ax.set_xlabel("Generation")
    ax.set_ylabel("Num Conflicting edges")
    ax.grid(True, alpha=0.3)
    ax.legend(loc="best", fontsize=9)

    fig.tight_layout()
    fig.savefig(output_path, dpi=200, bbox_inches="tight")
    plt.close(fig)


def parse_seed(path: Path) -> int | None:
    m = re.search(r"_seed(\d+)_", path.name)
    return int(m.group(1)) if m else None


def parse_run_prefix_from_initial(path: Path) -> str | None:
    m = re.match(r"(.+)_seed\d+_initial\.json$", path.name)
    return m.group(1) if m else None


def discover_run_prefixes() -> list[str]:
    prefixes: set[str] = set()
    for p in DATA_DIR.glob("*_seed*_initial.json"):
        prefix = parse_run_prefix_from_initial(p)
        if prefix is None:
            continue
        if RUN_PREFIX_FILTER and not prefix.startswith(RUN_PREFIX_FILTER):
            continue
        prefixes.add(prefix)
    return sorted(prefixes)


def draw_mean_conflicts_across_runs(run_mean_frames: dict[str, pd.DataFrame], output_path: Path) -> None:
    fig, ax = plt.subplots(figsize=(11.0, 6.2))

    for run_prefix, df in run_mean_frames.items():
        if "avg_conflicts" in df.columns:
            y = df["avg_conflicts"]
        else:
            y = df["conflicts"]
        ax.plot(df["generation"], y, linewidth=2.0, alpha=0.9, label=run_prefix)

    ax.set_title("Mean conflicts over time (across seeds)", fontsize=14, fontweight="bold")
    ax.set_xlabel("Generation")
    ax.set_ylabel("Num Conflicting edges")
    ax.grid(True, alpha=0.3)
    ax.legend(loc="best", fontsize=8)

    fig.tight_layout()
    fig.savefig(output_path, dpi=220, bbox_inches="tight")
    plt.close(fig)

def main() -> None:
    run_prefixes = discover_run_prefixes()
    if not run_prefixes:
        raise FileNotFoundError(
            "No files found"
        )

    PLOTS_DIR.mkdir(parents=True, exist_ok=True)

    run_mean_frames: dict[str, pd.DataFrame] = {}

    for run_prefix in run_prefixes:
        initial_files = sorted(DATA_DIR.glob(f"{run_prefix}_seed*_initial.json"))
        if not initial_files:
            continue

        run_plot_dir = PLOTS_DIR / run_prefix
        run_plot_dir.mkdir(parents=True, exist_ok=True)

        seed_frames: dict[int, pd.DataFrame] = {}

        for initial_path in initial_files:
            seed = parse_seed(initial_path)
            if seed is None:
                continue

            final_path = DATA_DIR / f"{run_prefix}_seed{seed}_final.json"
            conflicts_path = DATA_DIR / f"{run_prefix}_seed{seed}_conflicts.csv"
            if not final_path.exists() or not conflicts_path.exists():
                continue

            seed_plot_dir = run_plot_dir / f"seed{seed}"
            seed_plot_dir.mkdir(parents=True, exist_ok=True)

            conflicts_df = load_conflicts_csv(conflicts_path)
            seed_frames[seed] = conflicts_df

            draw_conflicts_over_time(conflicts_df, seed_plot_dir / "conflicts_over_time.png")

        if seed_frames:
            draw_conflicts_across_seeds(seed_frames, run_plot_dir / "conflicts_across_seeds.png")

        across_path = DATA_DIR / f"{run_prefix}_across_seeds_conflicts.csv"
        if across_path.exists():
            run_mean_frames[run_prefix] = pd.read_csv(across_path)
        elif seed_frames:
            run_mean_frames[run_prefix] = next(iter(seed_frames.values()))

    if run_mean_frames:
        draw_mean_conflicts_across_runs(
            run_mean_frames,
            PLOTS_DIR / f"{RUN_PREFIX_FILTER}_conflicts_across_runs.png",
        )

    for run_prefix in run_prefixes:
        print(f"- {PLOTS_DIR / run_prefix}")
    if run_mean_frames:
        print(f"- {PLOTS_DIR / f'{RUN_PREFIX_FILTER}_conflicts_across_runs.png'}")


if __name__ == "__main__":
    main()
