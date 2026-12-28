package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Sector
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice

val SpaceBeleren = card("Space Beleren") {
    startingLoyalty = 3
    manaCost = "{2}{W}{U}"
    colorIdentity = "UW"
    typeLine = "Legendary Planeswalker — Jace"
    oracleText = "Space sculptor (Space Beleren divides the battlefield into alpha, beta, and gamma sectors. If a creature isn't assigned to a sector, its controller assigns it to one. Opponents assign first.)\n" +
        "+1: Creatures in each sector can be blocked this turn only by creatures in the same sector.\n" +
        "−1: Put a +1/+1 counter on each creature in the sector of your choice.\n" +
        "−5: Destroy all creatures in the sector of your choice."

    keywords(Keyword.SPACE_SCULPTOR)

    loyaltyAbility(+1) {
        effect = Effects.RestrictBlockingToSameSector()
    }

    loyaltyAbility(-1) {
        effect = Effects.ChooseAction(
            choices = Sector.entries.map { sector ->
                EffectChoice(sector.label, Effects.Pipeline {
                    val creatures = gather(GameObjectFilter.Creature.inSector(sector))
                    run(Effects.AddCountersToCollection(creatures, CounterType.PLUS_ONE_PLUS_ONE))
                })
            },
            prompt = "Choose a sector to put a +1/+1 counter on each creature in it"
        )
    }

    loyaltyAbility(-5) {
        effect = Effects.ChooseAction(
            choices = Sector.entries.map { sector ->
                EffectChoice(sector.label, Effects.DestroyAll(GameObjectFilter.Creature.inSector(sector)))
            },
            prompt = "Choose a sector to destroy all creatures in it"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "178"
        artist = "Tyler Jacobson"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14ddb2e7-6bc6-43ce-aeec-175a0ce17ed5.jpg?1783920538"
        ruling("2022-10-07", "While Space Beleren is on the battlefield, any time there are creatures on the battlefield that aren’t assigned to a sector, those creatures are assigned to a sector by their controllers as a state-based action. First, all players who don’t control a Space Beleren (or another permanent with space sculptor, but come on) in turn order assign their creatures. Then all players who do control a Space Beleren in turn order assign their creatures.")
        ruling("2022-10-07", "For the last two abilities, you choose the sector as the ability resolves.")
        ruling("2022-10-07", "Sector assignment isn’t copiable. If a creature enters the battlefield as a copy of a creature in alpha sector, for example, its controller may assign it to any sector.")
        ruling("2022-10-07", "The sectors are essentially designations that change how Space Beleren’s other abilities will affect creatures on the battlefield. The sectors have no other effect on gameplay. Specifically, unless Space Beleren’s first loyalty ability has been activated, sector assignments have no effect on combat. A creature in one sector can block an attacking creature in another sector.")
        ruling("2022-10-07", "As soon as there are no permanents with space sculptor on the battlefield, all sector assignments are lost. Notably, this means that if Space Beleren’s +1 ability has been activated earlier in the turn, creatures are no longer restricted from blocking, so watch out! If another (or the same) Space Beleren returns to the battlefield, creatures on the battlefield at that time will once again be assigned to sectors, but their new sector assignments are not influenced by any previous sector assignments they may have had.")
        ruling("2022-10-07", "A creature that changes controllers maintains its sector assignment: its new controller can’t give it a new one.")
        ruling("2022-10-07", "A creature can never be in more than one sector. If Space Beleren is on the battlefield, another Space Beleren coming under a player’s control won’t affect any creature’s sector assignment.")
        ruling("2022-10-07", "Any time Space Beleren is on the battlefield, the battlefield is divided into three sectors: alpha, beta, and gamma. All creatures will be assigned to one of the three sectors.")
    }
}
