package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GraftedWargear = card("Grafted Wargear") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +3/+2.\n" +
        "Whenever this Equipment becomes unattached from a permanent, sacrifice that permanent.\n" +
        "Equip {0} ({0}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(3, 2, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.self.becomesUnattached()
        effect = Effects.SacrificeTarget(EffectTarget.AttachedToTriggeringPermanent)
    }

    equipAbility("{0}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/5269cfbd-1202-47fe-a12d-d95ff304b335.jpg?1783944381"
        ruling("2004-12-01", "If your Grafted Wargear somehow ends up on an opponent's creature and it then becomes unattached from that creature, you won't be able to sacrifice that creature because you don't control it.")
        ruling("2013-04-15", "You may activate this card's equip ability targeting the creature that it is currently attached to, even if it's the only creature you control. Since the equip ability costs zero, you can do this as many times as you like during your main phases, though it generally won't do anything.")
        ruling("2020-11-10", "Grafted Wargear becomes unattached from the creature it's equipping if you equip it to a new creature, if Grafted Wargear leaves the battlefield, if the equipped creature ceases to be a creature, or if Grafted Wargear ceases to be an Equipment. (It also becomes unattached if the equipped creature leaves the battlefield, but the triggered ability won't do anything in that case.)")
    }
}
