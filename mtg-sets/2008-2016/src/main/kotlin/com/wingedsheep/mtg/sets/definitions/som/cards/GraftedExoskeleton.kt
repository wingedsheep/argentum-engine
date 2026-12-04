package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Grafted Exoskeleton — Scars of Mirrodin #162
 * {4} · Artifact — Equipment
 *
 * Equipped creature gets +2/+2 and has infect.
 * Whenever this Equipment becomes unattached from a permanent, sacrifice that permanent.
 * Equip {2}
 *
 * The drawback is Stitcher's Graft's shape: `Triggers.self.becomesUnattached()` fires on every way
 * the Equipment comes off (re-equip, an unattach effect, either permanent leaving, the CR 704.5n
 * state-based unattach), and "that permanent" is [EffectTarget.AttachedToTriggeringPermanent], the
 * former host carried on the trigger. If the host itself left the battlefield, or you no longer
 * control it, the sacrifice does nothing — as the rulings require.
 */
val GraftedExoskeleton = card("Grafted Exoskeleton") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has infect. (It deals damage to creatures in the form of " +
        "-1/-1 counters and to players in the form of poison counters.)\n" +
        "Whenever this Equipment becomes unattached from a permanent, sacrifice that permanent.\n" +
        "Equip {2}"

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INFECT, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.self.becomesUnattached()
        effect = Effects.SacrificeTarget(EffectTarget.AttachedToTriggeringPermanent)
        description = "Whenever this Equipment becomes unattached from a permanent, sacrifice that permanent."
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "162"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9aa64374-0693-47c9-8b69-56def3817b14.jpg?1783941707"

        ruling("2011-01-01", "In addition to the effect of its equip ability, Grafted Exoskeleton becomes unattached from the creature it's equipping if a spell or ability (such as Fulgent Distraction) causes it to become unattached, if Grafted Exoskeleton leaves the battlefield, if the equipped creature ceases to be a creature, or if Grafted Exoskeleton ceases to be an Equipment. (It also becomes unattached if the equipped creature leaves the battlefield, but the triggered ability won't do anything in that case.)")
        ruling("2011-01-01", "If Grafted Exoskeleton's last ability triggers, but you don't control the permanent it became unattached from at the time that ability resolves (perhaps because another player has somehow gained control of it), you won't be able to sacrifice it.")
    }
}
