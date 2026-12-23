package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VeinwitchCoven = card("Veinwitch Coven") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Warlock"
    power = 3
    toughness = 3
    oracleText = "Menace\n" +
        "Whenever you gain life, you may pay {B}. If you do, return target creature card from your " +
        "graveyard to your hand."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.MayPay(Effects.PayMana("{B}"), Effects.ReturnToHand(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Caio Monteiro"
        flavorText = "Some Strixhaven study groups are more welcoming than others."
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b148be5f-892b-452a-b15e-89da1f3a2b20.jpg?1783927596"
        ruling("2021-04-16", "Each creature with lifelink dealing combat damage causes a separate life-gaining event. For example, if two creatures you control with lifelink deal combat damage at the same time, a \"whenever you gain life\" ability will trigger twice. However, if a single creature you control with lifelink deals combat damage to multiple creatures, players, and/or planeswalkers at the same time (perhaps because it has trample or was blocked by more than one creature), the ability will trigger only once.")
        ruling("2021-04-16", "An ability that triggers \"whenever you gain life\" triggers just once for each life-gaining event, no matter how much life you gain.")
        ruling("2021-04-16", "If you gain an amount of life \"for each\" of something, that life is gained as one event and the ability will trigger only once.")
        ruling("2021-04-16", "You may only pay {B} once for each life gain event.")
    }
}
