package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Petradon — Torment #108
 * {6}{R}{R} · Creature — Nightmare Beast · 5/6
 *
 * When this creature enters, exile two target lands.
 * When this creature leaves the battlefield, return the exiled cards to the battlefield under their
 * owners' control.
 * {R}: This creature gets +1/+0 until end of turn.
 *
 * Two separate linked triggers (CR 607.2a), as on [FacelessButcher]: if Petradon leaves before the
 * first resolves, the second finds nothing and the lands are exiled for good. Exactly two lands must
 * be targeted, so with only one in play the trigger is removed from the stack (CR 603.3d). If one
 * target becomes illegal, the other is still exiled (CR 608.2b).
 */
val Petradon = card("Petradon") {
    manaCost = "{6}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Nightmare Beast"
    power = 5
    toughness = 6
    oracleText = "When this creature enters, exile two target lands.\n" +
        "When this creature leaves the battlefield, return the exiled cards to the battlefield under their " +
        "owners' control.\n" +
        "{R}: This creature gets +1/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.Land, count = 2)
        effect = Effects.Pipeline {
            val lands = gather(CardSource.ChosenTargets)
            exile(lands, linkToSource = true)
        }
        description = "When this creature enters, exile two target lands."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
        description = "When this creature leaves the battlefield, return the exiled cards to the battlefield " +
            "under their owners' control."
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75ac6311-8516-4db2-8c1f-626f0db0d36f.jpg?1783945146"
    }
}
