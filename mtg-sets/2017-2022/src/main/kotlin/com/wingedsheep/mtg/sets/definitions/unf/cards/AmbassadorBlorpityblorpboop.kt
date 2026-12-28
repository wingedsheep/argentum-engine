package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AmbassadorBlorpityblorpboop = card("Ambassador Blorpityblorpboop") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Legendary Creature — Alien Advisor Guest"
    power = 3
    toughness = 3
    oracleText = "When Ambassador Blorpityblorpboop enters, you get {TK}{TK}{TK}, then you may put a sticker on a nonland permanent you own.\n" +
        "At the beginning of each combat, you may have Ambassador Blorpityblorpboop's base power become equal to the total power of all stickers on permanents you control and its base toughness become equal to those stickers' total toughness."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 3, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)
        optional = true
        val permanents = DynamicAmounts.battlefield(Player.You)
        effect = Effects.SetBasePowerAndToughness(
            permanents.sumStickerPower(), permanents.sumStickerToughness(),
            EffectTarget.Self, duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "161"
        artist = "Dave Greco"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49600fe1-8c1f-4940-bb1e-7e28131d6d5f.jpg?1783920546"
        ruling("2022-10-07", "It doesn’t matter if the stickers are on creatures. Any power and toughness stickers on noncreature permanents you control will also count.")
        ruling("2022-10-07", "If Ambassador Blorpityblorpboop has a power and toughness sticker on it, that sticker is included when calculating for the last ability.")
        ruling("2022-10-07", "Count only the powers and toughnesses of the stickers on permanents you control, not the actual powers and toughnesses of those permanents. For example, if a creature you control has a 4/4 sticker on it, but it also has three +1/+1 counters on it, it’s a 7/7 creature, but Ambassador Blorpityblorpboop’s base power and toughness would become 4/4.")
        ruling("2022-10-07", "Ambassador Blorpityblorpboop has received a minor update to clarify its function. Specifically, its ability causes its base power to match the total power of stickers you control, and its base toughness to match the total toughness of stickers you control. The updated wording appears above.")
        ruling("2022-10-07", "Although Ambassador Blorpityblorpboop’s last ability considers the power and toughness stickers of permanents you control, the card itself is not considered to be stickered unless there’s actually a sticker on it.")
        ruling("2022-10-07", "Ambassador Blorpityblorpboop counts all power and toughness stickers on all permanents you control, even if those power and toughness stickers don’t currently have any effect (possibly because you placed another power and toughness sticker on the same creature).")
        ruling("2022-10-07", "The base power and toughness change doesn’t end at end of turn; it lasts indefinitely, until Ambassador Blorpityblorpboop either leaves the battlefield or its base power and toughness changes again from another effect (for example, a power and toughness sticker being placed on it or its ability triggering again).")
    }
}
