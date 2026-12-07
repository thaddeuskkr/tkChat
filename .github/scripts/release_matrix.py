import json
import os
from pathlib import Path


def release_plan(platform_targets):
    groups = {"velocity": ["core", "velocity"]}
    for platform, targets in platform_targets.items():
        for target in targets:
            if platform == "forge":
                group = target
            else:
                major = target.split("-", 2)[1].split(".", 1)[0]
                group = f"{platform}-{major}.x"
            groups.setdefault(group, []).append(target)

    projects = [target for targets in groups.values() for target in targets]
    if len(projects) != len(set(projects)):
        raise ValueError("Duplicate projects in the release target manifest")

    release_projects = {target for target in projects if target != "core" and "-rc-" not in target}
    matrix = {
        "include": [
            {
                "name": targets[0] if len(targets) == 1 else group,
                "projects": " ".join(f":{target}" for target in targets),
                "upload": not release_projects.isdisjoint(targets),
            }
            for group, targets in groups.items()
        ]
    }
    return matrix, sorted(release_projects)


if __name__ == "__main__":
    manifest = Path("gradle/platform-targets.json").read_text(encoding="utf-8")
    matrix, release_projects = release_plan(json.loads(manifest))
    with Path(os.environ["GITHUB_OUTPUT"]).open("a", encoding="utf-8") as output:
        print(f"matrix={json.dumps(matrix, separators=(',', ':'))}", file=output)
        print(f"release_projects={' '.join(release_projects)}", file=output)
