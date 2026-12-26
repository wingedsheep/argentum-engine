package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SproutingPhytohydra = card("Sprouting Phytohydra") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Plant Hydra"
    power = 0
    toughness = 2
    oracleText = "Defender (This creature can't attack.)\n" +
        "Whenever this creature is dealt damage, you may create a token that's a copy of this creature."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.May(Effects.CreateTokenCopyOfSelf())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Heather Hudson"
        flavorText = "A hydra tender's problem isn't having enough defenses but enough pots."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a478eaa-2658-49db-965f-db25fc1d720e.jpg?1783943407"
        ruling("2006-05-01", "A token copy of Sprouting Phytohydra is created even if the damage dealt to Sprouting Phytohydra destroys it.")
        ruling("2006-05-01", "If a token copy of Sprouting Phytohydra is dealt damage, it will create another token copy.")
        ruling("2006-05-01", "If Cytoshape turns a creature into a copy of Sprouting Phytohydra, and that creature is dealt damage, the token that is put onto the battlefield is simply a copy of Sprouting Phytohydra. At the end of the turn, the Cytoshaped creature will revert back to what it was, but the token copying it will not.")
    }
}
