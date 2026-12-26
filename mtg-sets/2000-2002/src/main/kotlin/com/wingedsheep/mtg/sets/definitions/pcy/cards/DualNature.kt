package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DualNature = card("Dual Nature") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a nontoken creature enters, its controller creates a token that's a copy of that creature.\n" +
        "Whenever a nontoken creature leaves the battlefield, exile all tokens with the same name as that " +
        "creature.\n" +
        "When this enchantment leaves the battlefield, exile all tokens created with this enchantment."

    val original = GameObjectFilter.Creature.nontoken()

    triggeredAbility {
        trigger = Triggers.a(original).enters()
        effect = Effects.CreateTokenCopyOfTarget(
            target = EffectTarget.TriggeringEntity,
            controller = EffectTarget.ControllerOfTriggeringEntity,
            stampCreator = true
        )
    }

    triggeredAbility {
        trigger = Triggers.a(original).leaves()
        effect = Effects.Pipeline {
            val copies = gather(GameObjectFilter.Permanent.token().sharingNameWith(EffectTarget.TriggeringEntity))
            exile(copies)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.Pipeline {
            exile(gather(GameObjectFilter.Permanent.token().createdBySource()))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/6890e414-d7e1-4320-924c-083e65a2ae72.jpg?1783945773"
        ruling("2013-07-01", "If a legendary creature enters the battlefield, the token is put onto the battlefield and then the \"legend rule\" forces its controller to put either the original or the token into its owner's graveyard before any player can take any actions.")
        ruling("2009-10-01", "The token is not considered to have been kicked, even if the creature it's a copy of was kicked.")
        ruling("2004-10-04", "If Dual Nature leaves the battlefield between when it triggers and when a token is put onto the battlefield, that token remains on the battlefield indefinitely. It missed the separate ability which would have exiled the token.")
        ruling("2004-10-04", "If the original creature has any \"enters\" abilities, the copy will also have those.")
    }
}
