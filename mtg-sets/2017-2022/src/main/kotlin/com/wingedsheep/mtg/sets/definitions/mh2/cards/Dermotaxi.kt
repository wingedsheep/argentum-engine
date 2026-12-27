package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.effects.CopySourceRead
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Dermotaxi = card("Dermotaxi") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 0
    toughness = 0
    oracleText = "Imprint — As this Vehicle enters, exile a creature card from a graveyard.\n" +
        "Tap two untapped creatures you control: Until end of turn, this Vehicle becomes a copy of the exiled card, except it's a Vehicle artifact in addition to its other types."

    replacementEffect(
        OnEnterRun(Effects.Pipeline {
            val candidates = gather(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Creature)
            val imprint = chooseExactly(
                1, from = candidates,
                prompt = "Exile a creature card from a graveyard",
                selectedLabel = "Exile"
            )
            exile(imprint, linkToSource = true)
        })
    )

    activatedAbility {
        cost = Costs.TapPermanents(count = 2, filter = GameObjectFilter.Creature)
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = EffectTarget.LinkedExiledCard(),
            affected = EffectTarget.Self,
            sourceRead = CopySourceRead.CARD,
            duration = Duration.EndOfTurn,
            exceptions = CopyExceptions(
                addedCardTypes = setOf(CardType.ARTIFACT),
                addedSubtypes = setOf(Subtype("Vehicle"))
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "224"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43a37428-e969-4c0c-8e1c-55d1adf9c171.jpg?1783926805"
        ruling("2021-06-18", "The imprint ability is linked to the activated ability that makes Dermotaxi a creature. This means that the second ability refers only to the card exiled by the first, even if it becomes a copy of something that later exiles other cards.")
        ruling("2021-06-18", "If you activate the ability, but there's no exiled card to reference (perhaps because there wasn't one in any graveyard to imprint), the ability does nothing. Dermotaxi won't become a copy of anything.")
        ruling("2021-06-18", "Dermotaxi does not have a crew ability. Activating the ability to have it become a copy of the exiled card doesn't count as crewing a Vehicle. If a creature you tap to activate the ability has a triggered ability that triggers whenever it crews a Vehicle (such as that of Gearshift Ace), that ability won't trigger.")
        ruling("2021-06-18", "The choice of what card is exiled is a replacement effect, not a triggered ability. Players can't respond to the card being exiled.")
    }
}
