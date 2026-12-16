package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Darksteel Garrison — Future Sight #167
 * {2} · Artifact — Fortification
 *
 * Fortified land has indestructible.
 * Whenever fortified land becomes tapped, target creature gets +1/+1 until end of turn.
 * Fortify {3}
 *
 * "Fortified land" is the permanent this Fortification is attached to: the static grant reads the
 * attached scope ([GroupFilter.attachedCreature] is any attached permanent, not only creatures) and
 * the trigger is the ATTACHED binding of the cause-agnostic `becomesTapped()` — any tap, not only
 * for mana (per the ruling). The target is mandatory and any creature.
 */
val DarksteelGarrison = card("Darksteel Garrison") {
    manaCost = "{2}"
    typeLine = "Artifact — Fortification"
    oracleText = "Fortified land has indestructible.\nWhenever fortified land becomes tapped, target creature gets +1/+1 until end of turn.\nFortify {3} ({3}: Attach to target land you control. Fortify only as a sorcery. This card enters unattached and stays on the battlefield if the land leaves.)"

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 1, creature)
    }

    fortifyAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "167"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e77eaaa0-40f9-40e4-b0ba-5a8addd764d3.jpg?1783943091"
        ruling("2007-05-01", "Fortification is to lands what Equipment is to creatures. Except for the difference regarding what kind of permanent it can affect, Fortifications and Equipment follow the same rules.")
        ruling("2007-05-01", "If Darksteel Garrison and the fortified land would be destroyed at the same time, only Darksteel Garrison is destroyed.")
        ruling("2007-05-01", "The second ability triggers whenever the fortified land becomes tapped, not just when it's tapped for mana.")
        ruling("2007-05-01", "The triggered ability is mandatory. If you don't have a creature to target, you must target another player's creature, if possible.")
    }
}
