#!/usr/bin/env python3
"""Check the translation ledgers. --release requires real native approvals."""
import argparse
import json
from pathlib import Path
import xml.etree.ElementTree as ET
import re
from extract_ui import translation_items

ROOT = Path(__file__).resolve().parents[2]
LOCALES = ("hi", "es", "pt-BR", "de", "fr", "ja", "id")


def validate(release=False, root=ROOT):
    errors=[]
    proposal=json.loads((root/"tools/i18n/ui_resource_proposal.json").read_text())
    expected={r["key"]:r for r in translation_items(proposal)}
    xml=ET.parse(root/"app/src/main/res/values/strings_ui.xml").getroot()
    names=[e.get("name") for e in list(xml)]
    if len(names)!=len(set(names)): errors.append("Duplicate base resource key")
    resource_names={r["key"] for r in proposal["entries"]}|{r["name"] for r in proposal.get("manual_resources",[])}
    if set(names)!=resource_names: errors.append("Base English resources differ from proposal")
    summary={}
    for locale in LOCALES:
        data=json.loads((root/f"tools/i18n/drafts/{locale}.json").read_text())
        rows={r["key"]:r for r in data["entries"]}
        if set(rows)!=set(expected): errors.append(f"{locale}: resource set differs from English")
        summary[locale]={"draft":0,"missing":0,"reviewed":0}
        for key,row in rows.items():
            if row["source"]!=expected.get(key,{}).get("source"): errors.append(f"{locale}/{key}: source mismatch")
            status=row.get("status","missing")
            summary[locale][status]=summary[locale].get(status,0)+1
            if status=="reviewed" and (not row.get("translation") or not row.get("native_reviewer") or not row.get("reviewed_on")):
                errors.append(f"{locale}/{key}: approval evidence is incomplete")
            if row.get("translation") and sorted(re.findall(r"%\d+\$[dsf]",row["source"]))!=sorted(re.findall(r"%\d+\$[dsf]",row["translation"])):
                errors.append(f"{locale}/{key}: positional formatting arguments changed")
            if release and status!="reviewed": errors.append(f"{locale}/{key}: native review incomplete")
        if release and (data.get("catalogue_translation_status")!="reviewed" or not data.get("native_reviewer")):
            errors.append(f"{locale}: fold names and field notes need native review")
    if release and proposal["dynamic_migrations"]:
        errors.append("Dynamic UI strings still need reviewed resource/plural migration")
    return {"valid":not errors,"release_ready":release and not errors,"locales":summary,"errors":errors}


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--release",action="store_true")
    args=parser.parse_args()
    report=validate(args.release)
    display=dict(report)
    display["errors"]=report["errors"][:10]
    display["additional_errors"]=max(0,len(report["errors"])-10)
    print(json.dumps(display,indent=2))
    raise SystemExit(bool(report["errors"]))


if __name__=="__main__":main()
